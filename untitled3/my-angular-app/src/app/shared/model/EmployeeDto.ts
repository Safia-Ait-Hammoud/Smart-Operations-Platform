import {UserDto} from './userDto';

export type ExperienceLevel = 'JUNIOR' | 'MID' | 'SENIOR' | 'LEAD';

export interface EmployeeDto {
  id?:                       number;
  jobTitle:                 string;
  experienceLevel:          ExperienceLevel;
  hireDate:                 string;
  userDto: UserDto;
  departmentId:             number | null;
  skillIds:                 number[];
  currentWorkload?:         number;
  onTimeRate?:              number;
  tasksCompleted?:          number;
  consecutiveOverdueWeeks?: number;
  available?:               boolean;
}
