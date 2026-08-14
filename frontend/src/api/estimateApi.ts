import axios from 'axios';
import { API_BASE_URL } from './apiClient';

// Request DTO (백엔드 구조와 동일하게 맞춤)
export interface EstimateItemRequest {
  materialId: number;
  inputArea: number; // 입력된 ㎡
}

export interface ExtraCostItemRequest {
  commonCodeId: number;
  amount: number;
}

export interface EstimateCreateRequest {
  projectId: number;
  clientVendorId: number;
  authorUserId: number;
  marginRate?: number; // 사용자가 직접 설정한 마진율
  vatIncluded?: boolean; // 부가세(VAT) 10% 포함 여부
  items: EstimateItemRequest[];
  extraCosts?: ExtraCostItemRequest[]; // 철거비/운반비 등 추가경비
}

// Response DTO
export interface EstimateItemResponse {
  itemId: number;
  materialId: number;
  materialName: string;
  inputArea: number;
  calculatedQty: number; // 발주 수량
  materialCost: number;  // 원가
  laborCost: number;     // 인건비
  customerUnitPrice: number; // 청구 단가
  itemType?: string;
  distributionUnit?: string;
  specification?: string;
  vatApplicable?: boolean;
}

export interface ExtraCostResponse {
  extraCostId: number;
  commonCodeId: number;
  categoryName: string;
  amount: number;
  vatApplicable?: boolean;
}

export interface EstimateResponse {
  estimateId: number;
  projectId: number;
  projectName: string;
  clientVendorId?: number;
  clientVendorName?: string;
  totalAmount: number;
  marginRate?: number; // 적용된 마진율
  vatIncluded?: boolean; // 부가세(VAT) 10% 포함 여부
  vatAmount?: number; // 부가세 금액
  grandTotal?: number; // totalAmount + vatAmount (VAT 포함 최종 청구액)
  isFinal?: boolean;
  createdAt: string;
  items: EstimateItemResponse[];
  extraCosts?: ExtraCostResponse[];
}

// 스마트 견적 생성 API 호출 함수
export const createEstimate = async (requestData: EstimateCreateRequest): Promise<EstimateResponse> => {
  try {
    const response = await axios.post<EstimateResponse>(`${API_BASE_URL}/estimates`, requestData);
    return response.data;
  } catch (error) {
    console.error('스마트 견적 요청 실패:', error);
    throw error;
  }
};

// 현장별 견적서 목록 조회
export const fetchProjectEstimates = async (projectId: number): Promise<EstimateResponse[]> => {
  try {
    const response = await axios.get<EstimateResponse[]>(`${API_BASE_URL}/estimates/project/${projectId}`);
    return response.data;
  } catch (error) {
    console.error('현장별 견적 목록 조회 실패:', error);
    throw error;
  }
};

// 단건 견적서 조회 (기존 견적 기반 새 버전 생성용)
export const fetchEstimateById = async (estimateId: number): Promise<EstimateResponse> => {
  try {
    const response = await axios.get<EstimateResponse>(`${API_BASE_URL}/estimates/${estimateId}`);
    return response.data;
  } catch (error) {
    console.error('견적서 단건 조회 실패:', error);
    throw error;
  }
};

