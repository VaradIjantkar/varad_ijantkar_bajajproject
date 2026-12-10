import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { AuthResponse, SignupData } from '../models/auth';
import { Customer } from '../models/customer';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private apiUrl = '/api/auth';
  private tokenKey = 'banking_token';
  private userKey = 'banking_user';

  // The navbar reads this signal to show the logged in user's name.
  currentUser = signal<Customer | null>(this.readUserFromStorage());

  constructor(private http: HttpClient) {}

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/login`, { email, password })
      .pipe(tap((response) => this.saveSession(response)));
  }

  signup(data: SignupData): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/signup`, data)
      .pipe(tap((response) => this.saveSession(response)));
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.userKey);
    this.currentUser.set(null);
  }

  isLoggedIn(): boolean {
    return localStorage.getItem(this.tokenKey) !== null;
  }

  // Called after the profile is edited so the navbar shows the new name.
  updateCurrentUser(customer: Customer): void {
    localStorage.setItem(this.userKey, JSON.stringify(customer));
    this.currentUser.set(customer);
  }

  private saveSession(response: AuthResponse): void {
    localStorage.setItem(this.tokenKey, response.token);
    localStorage.setItem(this.userKey, JSON.stringify(response.customer));
    this.currentUser.set(response.customer);
  }

  private readUserFromStorage(): Customer | null {
    const user = localStorage.getItem(this.userKey);
    if (!user) {
      return null;
    }
    return JSON.parse(user) as Customer;
  }
}
