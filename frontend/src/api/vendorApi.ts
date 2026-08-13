import axios from 'axios';
import { API_BASE_URL } from './apiClient';

export interface VendorResponse {
  vendorId: number;
  vendorName: string;
  vendorType: string; // CLIENT, SUPPLIER, SUBCONTRACTOR
  businessType: string;
  businessNumber?: string;
  address?: string;
  contactPerson?: string;
  accountInfo?: string;
}

export const fetchAllVendors = async (): Promise<VendorResponse[]> => {
  const response = await axios.get<VendorResponse[]>(`${API_BASE_URL}/vendors`);
  return response.data;
};
