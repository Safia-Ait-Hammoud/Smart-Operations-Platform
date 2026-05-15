export type Role            = 'ADMIN' | 'MANAGER' | 'HR' | 'EMPLOYEE';
export interface UserDto{
  id?: number;
  firstName:  string;
  lastName:    string;
  email:       string;
  password: string;
  role:                     Role;
  isActive:                 boolean;
  createdAt? : string; //date
}
