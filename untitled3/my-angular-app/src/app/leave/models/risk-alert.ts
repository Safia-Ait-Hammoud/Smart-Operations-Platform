export interface RiskAlert {
  id: number;
  employeeId: number;
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  riskType: string;
  description: string;
  createdAt: string;
  resolved: boolean;
}