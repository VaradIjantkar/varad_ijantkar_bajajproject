import { Customer } from './customer';

export interface AuthResponse {
  token: string;
  customer: Customer;
}

export interface SignupData {
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  address: string;
  password: string;
}
