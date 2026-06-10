// employee.model.ts
export interface UserDto {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: string;
}

export interface Employee {
  id: number;
  jobTitle: string;
  experienceLevel: string;
  hireDate: string;
  departmentId: number;
  skillIds: number[];
  userDto: UserDto;
}
