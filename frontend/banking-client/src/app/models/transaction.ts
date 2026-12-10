export interface Transaction {
  id: number;
  type: string;
  amount: number;
  balanceAfter: number;
  createdAt: string;
}
