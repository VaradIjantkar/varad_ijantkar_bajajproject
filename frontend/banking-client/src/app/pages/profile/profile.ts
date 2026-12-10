import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CustomerInput } from '../../models/customer';
import { AuthService } from '../../services/auth.service';
import { CustomerService } from '../../services/customer.service';

@Component({
  selector: 'app-profile',
  imports: [FormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css',
})
export class Profile implements OnInit {
  form: CustomerInput = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    address: '',
  };

  errorMessage = signal('');
  successMessage = signal('');

  constructor(
    private customerService: CustomerService,
    public authService: AuthService,
  ) {}

  ngOnInit(): void {
    const customer = this.authService.currentUser();

    if (!customer) {
      return;
    }

    this.form = {
      firstName: customer.firstName,
      lastName: customer.lastName,
      email: customer.email,
      phone: customer.phone,
      address: customer.address,
    };
  }

  save(): void {
    this.errorMessage.set('');
    this.successMessage.set('');

    const customer = this.authService.currentUser();

    if (!customer) {
      return;
    }

    this.customerService.update(customer.id, this.form).subscribe({
      next: (updated) => {
        this.authService.updateCurrentUser(updated);
        this.successMessage.set('Your profile has been updated.');
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  private readError(err: any): string {
    if (err.error && err.error.message) {
      return err.error.message;
    }
    return 'Could not reach the server. Please try again.';
  }
}
