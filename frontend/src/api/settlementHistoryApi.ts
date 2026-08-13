import axios from 'axios';
import { API_BASE_URL } from './apiClient';

export interface ProjectSettlementSummary {
  projectId: number;
  projectName: string;
  clientName: string;
  status: string; // '견적중' | '수주' | '공사중' | '완료'
  totalAmount: number;
  collectedAmount?: number;
  discountAmount?: number;
  expenseAmount: number;
  plannedExpense?: number;
  netProfit: number;
  completionDate: string;
}

export interface SettlementHistoryResponse {
  year: number;
  availableYears?: number[];
  totalProjects: number;
  totalRevenue: number;
  estimatedRevenue?: number;
  totalExpense: number;
  plannedExpense?: number;
  netProfit: number;
  profitMargin: number;
  items: ProjectSettlementSummary[];
}

export async function fetchSettlementHistory(year: number = 2026, keyword: string = ''): Promise<SettlementHistoryResponse> {
  try {
    const res = await axios.get<SettlementHistoryResponse>(`${API_BASE_URL}/settlements/history`, {
      params: { year, keyword }
    });
    return res.data;
  } catch (error) {
    console.error('정산 이력 조회 실패:', error);
    throw error;
  }
}
