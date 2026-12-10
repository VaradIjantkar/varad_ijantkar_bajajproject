import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AccountService } from '../../services/account.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-signup',
  imports: [FormsModule, RouterLink],
  templateUrl: './signup.html',
  styleUrl: './signup.css',
})
export class Signup implements OnInit {
  firstName = '';
  lastName = '';
  email = '';
  phone = '';
  address = '';
  password = '';

  errorMessage = signal('');
  loading = signal(false);

  constructor(
    private authService: AuthService,
    private accountService: AccountService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    // Already logged in? Then the signup page is not needed.
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/dashboard']);
    }
  }

  signup(): void {
    this.errorMessage.set('');
    this.loading.set(true);

    this.authService
      .signup({
        firstName: this.firstName,
        lastName: this.lastName,
        email: this.email,
        phone: this.phone,
        address: this.address,
        password: this.password,
      })
      .subscribe({
        next: (response) => {
          // Every new customer starts with one savings account.
          this.accountService
            .create({
              customerId: response.customer.id,
              accountType: 'SAVINGS',
              initialDeposit: 0,
            })
            .subscribe({
              next: () => this.router.navigate(['/dashboard']),
              error: () => this.router.navigate(['/dashboard']),
            });
        },
        error: (err) => {
          this.loading.set(false);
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
