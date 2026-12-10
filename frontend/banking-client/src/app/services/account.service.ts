import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Account } from '../models/account';
import { Transaction } from '../models/transaction';

export interface NewAccount {
  customerId: number;
  accountType: string;
  initialDeposit: number;
}

@Injectable({ providedIn: 'root' })
export class AccountService {
  private apiUrl = '/api/accounts';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Account[]> {
    return this.http.get<Account[]>(this.apiUrl);
  }

  getByCustomer(customerId: number): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.apiUrl}/customer/${customerId}`);
  }

  getTransactions(accountId: number): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(`${this.apiUrl}/${accountId}/transactions`);
  }

  create(account: NewAccount): Observable<Account> {
    return this.http.post<Account>(this.apiUrl, account);
  }

  deposit(id: number, amount: number): Observable<Account> {
    return this.http.post<Account>(`${this.apiUrl}/${id}/deposit`, { amount });
  }

  withdraw(id: number, amount: number): Observable<Account> {
    return this.http.post<Account>(`${this.apiUrl}/${id}/withdraw`, { amount });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
