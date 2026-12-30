import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import {
  ApplicationItem,
  ApplicationStatus,
  CreateApplicationRequest,
  CreateDocumentRequest,
  DocumentItem,
  TaskDependency,
  TaskItem,
  TaskStatus,
  RiskAssessment,
  FailureChain,
  Recommendation,
  SimulationRequest,
  SimulationResult,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl;

  applications(): Observable<ApplicationItem[]> {
    return this.http.get<ApplicationItem[]>(`${this.baseUrl}/applications`);
  }

  createApplication(request: CreateApplicationRequest): Observable<ApplicationItem> {
    return this.http.post<ApplicationItem>(`${this.baseUrl}/applications`, request);
  }

  updateApplicationStatus(id: number, status: ApplicationStatus): Observable<ApplicationItem> {
    return this.http.patch<ApplicationItem>(`${this.baseUrl}/applications/${id}/status`, { status });
  }

  tasks(applicationId: number): Observable<TaskItem[]> {
    return this.http.get<TaskItem[]>(`${this.baseUrl}/applications/${applicationId}/tasks`);
  }

  createTask(applicationId: number, request: { title: string; description: string; dueDate: string | null }): Observable<TaskItem> {
    return this.http.post<TaskItem>(`${this.baseUrl}/applications/${applicationId}/tasks`, request);
  }

  updateTaskStatus(taskId: number, status: TaskStatus): Observable<TaskItem> {
    return this.http.patch<TaskItem>(`${this.baseUrl}/tasks/${taskId}/status`, { status });
  }

  documents(applicationId: number): Observable<DocumentItem[]> {
    return this.http.get<DocumentItem[]>(`${this.baseUrl}/applications/${applicationId}/documents`);
  }

  createDocument(applicationId: number, request: CreateDocumentRequest): Observable<DocumentItem> {
    return this.http.post<DocumentItem>(`${this.baseUrl}/applications/${applicationId}/documents`, request);
  }

  dependencies(applicationId: number): Observable<TaskDependency[]> {
    return this.http.get<TaskDependency[]>(`${this.baseUrl}/applications/${applicationId}/dependencies`);
  }

  risk(applicationId: number): Observable<RiskAssessment> {
    return this.http.get<RiskAssessment>(`${this.baseUrl}/applications/${applicationId}/risk`);
  }

  failureChain(applicationId: number): Observable<FailureChain> {
    return this.http.get<FailureChain>(`${this.baseUrl}/applications/${applicationId}/failure-chain`);
  }

  recommendations(applicationId: number): Observable<Recommendation[]> {
    return this.http.get<Recommendation[]>(`${this.baseUrl}/applications/${applicationId}/recommendations`);
  }

  simulate(applicationId: number, request: SimulationRequest): Observable<SimulationResult> {
    return this.http.post<SimulationResult>(`${this.baseUrl}/applications/${applicationId}/simulate`, request);
  }

  createDependency(applicationId: number, prerequisiteTaskId: number, dependentTaskId: number): Observable<TaskDependency> {
    return this.http.post<TaskDependency>(`${this.baseUrl}/applications/${applicationId}/dependencies`, {
      prerequisiteTaskId,
      dependentTaskId,
    });
  }
}
