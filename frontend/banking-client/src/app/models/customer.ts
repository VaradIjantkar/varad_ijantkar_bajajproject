export interface Customer {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  address: string;
}

// The form does not have an id, so we use this type for new/edited customers.
export type CustomerInput = Omit<Customer, 'id'>;
