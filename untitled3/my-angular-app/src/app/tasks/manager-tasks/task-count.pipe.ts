import { Pipe, PipeTransform } from '@angular/core';
import { TaskDto } from '../tasks-services/task.service';

@Pipe({ name: 'taskCount',
    standalone: true
 })
export class TaskCountPipe implements PipeTransform {
  transform(tasks: TaskDto[], status: string): number {
    return tasks.filter(t => t.status === status).length;
  }
}