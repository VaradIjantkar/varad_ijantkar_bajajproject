import { Component, OnInit, computed, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Account } from '../../models/account';
import { Transaction } from '../../models/transaction';
import { AccountService } from '../../services/account.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-accounts',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class Accounts implements OnInit {
  // Only the accounts of the logged in customer are shown here.
  accounts = signal<Account[]>([]);
  transactions = signal<Transaction[]>([]);
  searchText = signal('');

  errorMessage = signal('');
  successMessage = signal('');

  moneyForm = {
    accountId: null as number | null,
    amount: null as number | null,
  };

  // Simple filter on the accounts that are already loaded.
  filteredAccounts = computed(() => {
    const text = this.searchText().trim().toLowerCase();

    if (!text) {
      return this.accounts();
    }

    return this.accounts().filter(
      (account) =>
        account.accountNumber.toLowerCase().includes(text) ||
        account.accountType.toLowerCase().includes(text),
    );
  });

  constructor(
    private accountService: AccountService,
    public authService: AuthService,
  ) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    const customer = this.authService.currentUser();

    if (!customer) {
      return;
    }

    this.accountService.getByCustomer(customer.id).subscribe({
      next: (data) => {
        this.accounts.set(data);

        if (data.length === 0) {
          this.moneyForm.accountId = null;
          this.transactions.set([]);
          return;
        }

        // Keep the selected account if it still exists, otherwise use the first one.
        const selectedStillExists = data.some((a) => a.id === this.moneyForm.accountId);
        if (!selectedStillExists) {
          this.moneyForm.accountId = data[0].id;
        }

        this.loadTransactions();
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  loadTransactions(): void {
    const accountId = this.moneyForm.accountId;

    if (accountId === null) {
      this.transactions.set([]);
      return;
    }

    this.accountService.getTransactions(accountId).subscribe({
      next: (data) => {
        this.transactions.set(data);
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  onAccountChange(): void {
    this.loadTransactions();
  }

  onSearch(value: string): void {
    this.searchText.set(value);
  }

  deposit(): void {
    this.clearMessages();
    const accountId = this.moneyForm.accountId;
    const amount = this.moneyForm.amount;

    if (accountId === null || amount === null || amount <= 0) {
      this.errorMessage.set('Please select an account and enter an amount.');
      return;
    }

    this.accountService.deposit(accountId, amount).subscribe({
      next: () => {
        this.successMessage.set('Money deposited successfully.');
        this.moneyForm.amount = null;
        this.loadAccounts();
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  withdraw(): void {
    this.clearMessages();
    const accountId = this.moneyForm.accountId;
    const amount = this.moneyForm.amount;

    if (accountId === null || amount === null || amount <= 0) {
      this.errorMessage.set('Please select an account and enter an amount.');
      return;
    }

    this.accountService.withdraw(accountId, amount).subscribe({
      next: () => {
        this.successMessage.set('Money withdrawn successfully.');
        this.moneyForm.amount = null;
        this.loadAccounts();
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
  }

  closeAccount(account: Account): void {
    const sure = confirm(`Close account ${account.accountNumber}? This cannot be undone.`);
    if (!sure) {
      return;
    }

    this.clearMessages();

    this.accountService.delete(account.id).subscribe({
      next: () => {
        this.successMessage.set('Account closed.');
        if (this.moneyForm.accountId === account.id) {
          this.moneyForm.accountId = null;
        }
        this.loadAccounts();
      },
      error: (err) => {
        this.errorMessage.set(this.readError(err));
      },
    });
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
