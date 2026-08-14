import axios from 'axios';

// 모든 api/*.ts 모듈이 공유하는 axios 클라이언트 설정.
//
// main.tsx가 앱 부팅 시 이 axios 기본 인스턴스에 baseURL(Electron/웹 분기),
// 인증 토큰 첨부, 401/403 세션 만료 처리 인터셉터를 전역으로 등록한다.
// 여기서 axios.create()로 새 인스턴스를 만들면 그 설정을 다시 등록해야 하므로,
// 기본 인스턴스를 그대로 재사용하고 반복되던 API_BASE_URL 상수만 한 곳으로 모은다.
export const API_BASE_URL = '/api';

// 백엔드 GlobalExceptionHandler가 주는 에러 응답에서 사람이 읽을 메시지를 뽑아낸다.
// - 우리 서비스 예외: { message: "..." }
// - 표준 Spring 검증/파싱 오류(ProblemDetail): { detail: "...", ... }
export function getErrorMessage(error: unknown, fallback = '오류가 발생했습니다. 잠시 후 다시 시도해주세요.'): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;
    if (data && typeof data === 'object') {
      const withMessage = data as { message?: unknown };
      if (typeof withMessage.message === 'string' && withMessage.message.trim()) {
        return withMessage.message;
      }
      const withDetail = data as { detail?: unknown };
      if (typeof withDetail.detail === 'string' && withDetail.detail.trim()) {
        return withDetail.detail;
      }
    }
  }
  return fallback;
}

// responseType: 'blob'으로 요청한 경우, 에러 응답 본문도 Blob으로 오기 때문에
// getErrorMessage가 바로 읽지 못한다. Blob을 텍스트로 변환해 파싱한 뒤 메시지를 뽑아낸다.
export async function getBlobErrorMessage(error: unknown, fallback = '오류가 발생했습니다. 잠시 후 다시 시도해주세요.'): Promise<string> {
  if (axios.isAxiosError(error) && error.response?.data instanceof Blob) {
    try {
      const text = await error.response.data.text();
      const parsed = JSON.parse(text) as { message?: unknown; detail?: unknown };
      if (typeof parsed.message === 'string' && parsed.message.trim()) return parsed.message;
      if (typeof parsed.detail === 'string' && parsed.detail.trim()) return parsed.detail;
    } catch {
      // 본문이 JSON이 아니면 무시하고 기본 메시지로 대체
    }
    return fallback;
  }
  return getErrorMessage(error, fallback);
}
