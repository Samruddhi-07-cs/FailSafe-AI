export type UserRole = 'STUDENT' | 'OFFICER';
export type ApplicationType = 'ADMISSION' | 'SCHOLARSHIP';
export type ApplicationStatus = 'DRAFT' | 'SUBMITTED' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | 'WITHDRAWN';
export type TaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'BLOCKED';
export type DocumentVerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED' | 'MISMATCH';

export interface UserProfile {
  id: number;
  fullName: string;
  email: string;
  role: UserRole;
  createdAt: string;
  updatedAt: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: 'Bearer';
  expiresIn: number;
  user: UserProfile;
}

export interface ApplicationItem {
  id: number;
  ownerId: number;
  type: ApplicationType;
  title: string;
  deadline: string;
  status: ApplicationStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CreateApplicationRequest {
  type: ApplicationType;
  title: string;
  deadline: string;
}

export interface TaskItem {
  id: number;
  applicationId: number;
  title: string;
  description: string | null;
  dueDate: string | null;
  status: TaskStatus;
  createdAt: string;
  updatedAt: string;
}

export interface TaskDependency {
  id: number;
  prerequisiteTaskId: number;
  dependentTaskId: number;
  createdAt: string;
}

export interface RiskAssessment {
  applicationId: number;
  score: number;
  classification: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  deadlineRisk: number;
  missingDocumentRisk: number;
  dependencyRisk: number;
  verificationDelayRisk: number;
  factors: string[];
  calculatedAt: string;
}

export interface FailureChainNode {
  id: number;
  title: string;
  status: TaskStatus;
  downstreamTaskIds: number[];
}

export interface FailureChainEdge {
  prerequisiteTaskId: number;
  dependentTaskId: number;
}

export interface FailureChain {
  blockedTaskCount: number;
  blockedTasks: FailureChainNode[];
  edges: FailureChainEdge[];
  criticalPathTaskIds: number[];
  criticalPathTitles: string[];
}

export interface Recommendation {
  id: number;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  title: string;
  explanation: string;
  createdAt: string;
}

export interface SimulationRequest {
  taskDurationDays: Record<number, number>;
  verificationDelayDays: number;
}

export interface SimulationResult {
  baselineScore: number;
  projectedScore: number;
  scoreChange: number;
  baselineCompletion: string;
  projectedCompletion: string;
  verificationDelayDays: number;
  taskDurationOverrideCount: number;
}

export interface DocumentItem {
  id: number;
  applicationId: number;
  documentType: string;
  fileName: string;
  contentType: string;
  required: boolean;
  verificationStatus: DocumentVerificationStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CreateDocumentRequest {
  documentType: string;
  fileName: string;
  contentType: string;
  storageReference: string;
  required: boolean;
}

export interface ApiErrorResponse {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  path?: string;
  details?: Record<string, string>;
}
