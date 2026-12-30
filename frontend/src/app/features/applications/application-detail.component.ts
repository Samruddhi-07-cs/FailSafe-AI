import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import {
  ApiErrorResponse,
  ApplicationItem,
  ApplicationStatus,
  DocumentItem,
  DocumentVerificationStatus,
  TaskDependency,
  TaskItem,
  TaskStatus,
  RiskAssessment,
  FailureChain,
  Recommendation,
  SimulationResult,
} from '../../core/models';

@Component({
  selector: 'app-application-detail',
  standalone: true,
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './application-detail.component.html',
  styleUrl: './application-detail.component.scss',
})
export class ApplicationDetailComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly applicationId = Number(this.route.snapshot.paramMap.get('id'));

  readonly application = signal<ApplicationItem | null>(null);
  readonly tasks = signal<TaskItem[]>([]);
  readonly documents = signal<DocumentItem[]>([]);
  readonly dependencies = signal<TaskDependency[]>([]);
  readonly risk = signal<RiskAssessment | null>(null);
  readonly chain = signal<FailureChain | null>(null);
  readonly recommendations = signal<Recommendation[]>([]);
  readonly simulation = signal<SimulationResult | null>(null);
  readonly activeTab = signal<'tasks' | 'documents' | 'risk'>('tasks');
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  taskTitle = '';
  taskDescription = '';
  taskDueDate = '';
  prerequisiteTaskId = '';
  dependentTaskId = '';
  documentType = 'INCOME_CERTIFICATE';
  fileName = '';
  contentType = 'application/pdf';
  storageReference = '';
  documentRequired = true;

  ngOnInit(): void {
    void this.load();
  }

  async load(): Promise<void> {
    this.loading.set(true);
    this.errorMessage.set('');
    try {
      const [application, tasks, documents, dependencies, risk, chain, recommendations] = await Promise.all([
        firstValueFrom(this.api.applications()).then((items) => items.find((item) => item.id === this.applicationId) ?? null),
        firstValueFrom(this.api.tasks(this.applicationId)),
        firstValueFrom(this.api.documents(this.applicationId)),
        firstValueFrom(this.api.dependencies(this.applicationId)),
        firstValueFrom(this.api.risk(this.applicationId)),
        firstValueFrom(this.api.failureChain(this.applicationId)),
        firstValueFrom(this.api.recommendations(this.applicationId)),
      ]);
      if (!application) throw new Error('Application not found');
      this.application.set(application);
      this.tasks.set(tasks);
      this.documents.set(documents);
      this.dependencies.set(dependencies);
      this.risk.set(risk);
      this.chain.set(chain);
      this.recommendations.set(recommendations);
    } catch (error) {
      const apiError = error as { error?: ApiErrorResponse; message?: string };
      this.errorMessage.set(apiError.error?.message ?? apiError.message ?? 'This application could not be loaded.');
    } finally {
      this.loading.set(false);
    }
  }

  async addTask(form: NgForm): Promise<void> {
    this.errorMessage.set('');
    this.successMessage.set('');
    if (form.invalid) return;
    this.saving.set(true);
    try {
      await firstValueFrom(this.api.createTask(this.applicationId, {
        title: this.taskTitle.trim(),
        description: this.taskDescription.trim(),
        dueDate: this.taskDueDate || null,
      }));
      form.resetForm();
      this.taskTitle = '';
      this.taskDescription = '';
      this.taskDueDate = '';
      this.successMessage.set('Task added to your application.');
      await this.load();
    } catch (error) {
      this.showApiError(error, 'The task could not be added.');
    } finally {
      this.saving.set(false);
    }
  }

  async changeTaskStatus(task: TaskItem, status: TaskStatus): Promise<void> {
    this.errorMessage.set('');
    this.successMessage.set('');
    try {
      await firstValueFrom(this.api.updateTaskStatus(task.id, status));
      this.successMessage.set('Task status updated.');
      await this.load();
    } catch (error) {
      this.showApiError(error, 'Task status could not be changed. Check its prerequisites.');
    }
  }

  async addDependency(form: NgForm): Promise<void> {
    this.errorMessage.set('');
    this.successMessage.set('');
    if (form.invalid || !this.prerequisiteTaskId || !this.dependentTaskId) return;
    this.saving.set(true);
    try {
      await firstValueFrom(this.api.createDependency(this.applicationId,
        Number(this.prerequisiteTaskId), Number(this.dependentTaskId)));
      form.resetForm();
      this.prerequisiteTaskId = '';
      this.dependentTaskId = '';
      this.successMessage.set('Task dependency added.');
      await this.load();
    } catch (error) {
      this.showApiError(error, 'Dependency could not be added. Check for a duplicate or circular link.');
    } finally {
      this.saving.set(false);
    }
  }

  async addDocument(form: NgForm): Promise<void> {
    this.errorMessage.set('');
    this.successMessage.set('');
    if (form.invalid) return;
    this.saving.set(true);
    try {
      await firstValueFrom(this.api.createDocument(this.applicationId, {
        documentType: this.documentType.trim(),
        fileName: this.fileName.trim(),
        contentType: this.contentType,
        storageReference: this.storageReference.trim(),
        required: this.documentRequired,
      }));
      form.resetForm({ documentType: 'INCOME_CERTIFICATE', contentType: 'application/pdf', required: true });
      this.documentType = 'INCOME_CERTIFICATE';
      this.fileName = '';
      this.contentType = 'application/pdf';
      this.storageReference = '';
      this.documentRequired = true;
      this.successMessage.set('Document metadata added.');
      await this.load();
    } catch (error) {
      this.showApiError(error, 'Document metadata could not be saved.');
    } finally {
      this.saving.set(false);
    }
  }

  verificationDelayDays = 0;
  taskDurationDays = 3;

  async runSimulation(): Promise<void> {
    this.errorMessage.set('');
    const overrides: Record<number, number> = {};
    for (const task of this.tasks()) overrides[task.id] = this.taskDurationDays;
    try {
      const result = await firstValueFrom(this.api.simulate(this.applicationId, {
        taskDurationDays: overrides,
        verificationDelayDays: this.verificationDelayDays,
      }));
      this.simulation.set(result);
      this.successMessage.set('What-if scenario calculated.');
    } catch (error) {
      this.showApiError(error, 'The what-if scenario could not be calculated.');
    }
  }

  riskClass(): string {
    return `risk--${this.risk()?.classification.toLowerCase() ?? 'low'}`;
  }

  async submitApplication(): Promise<void> {
    this.errorMessage.set('');
    try {
      const updated = await firstValueFrom(this.api.updateApplicationStatus(this.applicationId, 'SUBMITTED'));
      this.application.set(updated);
      this.successMessage.set('Application marked as submitted.');
    } catch (error) {
      this.showApiError(error, 'The application status could not be updated.');
    }
  }

  taskStatusLabel(status: TaskStatus): string {
    return status.replaceAll('_', ' ');
  }

  statusClass(status: string): string {
    return `status--${status.toLowerCase().replaceAll('_', '-')}`;
  }

  private showApiError(error: unknown, fallback: string): void {
    const apiError = error as { error?: ApiErrorResponse };
    this.errorMessage.set(apiError.error?.message ?? fallback);
  }
}
