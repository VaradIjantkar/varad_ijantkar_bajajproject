import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Customer, CustomerInput } from '../../models/customer';
import { CustomerService } from '../../services/customer.service';

@Component({
  selector: 'app-customers',
  imports: [FormsModule],
  templateUrl: './customers.html',
  styleUrl: './customers.css',
})
export class Customers implements OnInit {
  // Angular updates the screen when a signal changes, so we use signals for the data.
  customers = signal<Customer[]>([]);
  editingId = signal<number | null>(null);
  errorMessage = signal('');
  successMessage = signal('');

  searchText = '';

  form: CustomerInput = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    address: '',
  };

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.customerService.getAll(this.searchText).subscribe({
      next: (data) => {
        this.customers.set(data);
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  onSearch(value: string): void {
    this.searchText = value;
    this.loadCustomers();
  }

  save(): void {
    this.clearMessages();
    const id = this.editingId();

    if (id === null) {
      this.customerService.create(this.form).subscribe({
        next: () => {
          this.successMessage.set('Customer added successfully.');
          this.resetForm();
          this.loadCustomers();
        },
        error: (err) => {
          this.errorMessage.set(this.readError(err));
        },
      });
      return;
    }

    this.customerService.update(id, this.form).subscribe({
      next: () => {
        this.successMessage.set('Customer updated successfully.');
        this.resetForm();
        this.loadCustomers();
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  edit(customer: Customer): void {
    this.clearMessages();
    this.editingId.set(customer.id);
    this.form = {
      firstName: customer.firstName,
      lastName: customer.lastName,
      email: customer.email,
      phone: customer.phone,
      address: customer.address,
    };
  }

  cancelEdit(): void {
    this.resetForm();
    this.clearMessages();
  }

  remove(customer: Customer): void {
    const sure = confirm(`Delete ${customer.firstName} ${customer.lastName}?`);
    if (!sure) {
      return;
    }

    this.customerService.delete(customer.id).subscribe({
      next: () => {
        this.successMessage.set('Customer deleted.');
        this.loadCustomers();
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  private resetForm(): void {
    this.editingId.set(null);
    this.form = {
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      address: '',
    };
  }

  private clearMessages(): void {
    this.errorMessage.set('');
    this.successMessage.set('');
  }

  private readError(err: any): string {
    if (err.error && err.error.message) {
      return err.error.message;
    }
    return 'Could not reach the server. Please try again.';
  }
}
