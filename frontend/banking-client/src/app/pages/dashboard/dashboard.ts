import { Component, OnInit, computed, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Account } from '../../models/account';
import { AccountService } from '../../services/account.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard implements OnInit {
  accounts = signal<Account[]>([]);
  errorMessage = signal('');

  // Total of all balances, recalculated automatically when accounts change.
  totalBalance = computed(() =>
    this.accounts().reduce((total, account) => total + account.balance, 0),
  );

  constructor(
    public authService: AuthService,
    private accountService: AccountService,
  ) {}

  ngOnInit(): void {
    const customer = this.authService.currentUser();

    if (!customer) {
      return;
    }

    this.accountService.getByCustomer(customer.id).subscribe({
      next: (data) => {
        this.accounts.set(data);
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
