from pydantic import BaseModel

class ProductivityFeatures(BaseModel):
	experience_level: str
	scenario: str
	tasks_completed: int
	tasks_assigned: int
	completion_rate: float
	tasks_overdue: int
	on_time_delivery_rate: float
	hours_ratio: float
	workload_percent: float
	leave_days: int
	sick_leave_days: int
	days_worked: int
	productivity_trend: float

