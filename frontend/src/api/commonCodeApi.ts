import axios from 'axios';
import { API_BASE_URL } from './apiClient';

export interface CommonCodeResponse {
  codeId: number;
  codeGroup: string;
  codeKey: string;
  codeValue: string;
  sortOrder: number;
  vatApplicable: boolean;
}

export interface CommonCodeRequest {
  codeGroup: string;
  codeKey: string;
  codeValue: string;
  sortOrder?: number;
  vatApplicable?: boolean;
}

export const fetchCommonCodes = async (): Promise<CommonCodeResponse[]> => {
  try {
    const response = await axios.get<CommonCodeResponse[]>(`${API_BASE_URL}/common-codes`);
    return response.data;
  } catch (error) {
    console.error('공통코드 목록 조회 실패:', error);
    throw error;
  }
};

export const fetchCommonCodesByGroup = async (group: string): Promise<CommonCodeResponse[]> => {
  try {
    const response = await axios.get<CommonCodeResponse[]>(`${API_BASE_URL}/common-codes/group/${group}`);
    return response.data;
  } catch (error) {
    console.error('공통코드 그룹 조회 실패:', error);
    throw error;
  }
};

export const createCommonCode = async (request: CommonCodeRequest): Promise<CommonCodeResponse> => {
  try {
    const response = await axios.post<CommonCodeResponse>(`${API_BASE_URL}/common-codes`, request);
    return response.data;
  } catch (error) {
    console.error('공통코드 등록 실패:', error);
    throw error;
  }
};

export const updateCommonCode = async (codeId: number, request: CommonCodeRequest): Promise<CommonCodeResponse> => {
  try {
    const response = await axios.put<CommonCodeResponse>(`${API_BASE_URL}/common-codes/${codeId}`, request);
    return response.data;
  } catch (error) {
    console.error('공통코드 수정 실패:', error);
    throw error;
  }
};

export const deleteCommonCode = async (codeId: number): Promise<void> => {
  try {
    await axios.delete(`${API_BASE_URL}/common-codes/${codeId}`);
  } catch (error) {
    console.error('공통코드 삭제 실패:', error);
    throw error;
  }
};
