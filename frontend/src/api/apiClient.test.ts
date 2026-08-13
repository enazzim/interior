import { describe, it, expect } from 'vitest';
import { getErrorMessage, getBlobErrorMessage } from './apiClient';

// axios.isAxiosError()는 내부적으로 payload.isAxiosError === true 여부만 확인하므로,
// 실제 AxiosError를 만들 필요 없이 같은 모양의 평범한 객체로 흉내낼 수 있다.
function fakeAxiosError(data: unknown) {
  return { isAxiosError: true, response: { data } };
}

describe('getErrorMessage', () => {
  it('백엔드의 { message } 형태 응답에서 메시지를 꺼낸다', () => {
    const error = fakeAxiosError({ message: 'materialName: 자재명은 필수입니다.' });
    expect(getErrorMessage(error)).toBe('materialName: 자재명은 필수입니다.');
  });

  it('표준 Spring ProblemDetail의 { detail } 형태 응답에서 메시지를 꺼낸다', () => {
    const error = fakeAxiosError({ detail: 'Failed to read request', status: 400, title: 'Bad Request' });
    expect(getErrorMessage(error)).toBe('Failed to read request');
  });

  it('message가 우선이고, 없을 때만 detail을 사용한다', () => {
    const error = fakeAxiosError({ message: '견적서를 찾을 수 없습니다.', detail: 'ignored' });
    expect(getErrorMessage(error)).toBe('견적서를 찾을 수 없습니다.');
  });

  it('axios 에러가 아니거나 본문이 없으면 기본 메시지를 반환한다', () => {
    expect(getErrorMessage(new Error('network down'), '기본 메시지')).toBe('기본 메시지');
    expect(getErrorMessage(fakeAxiosError(undefined), '기본 메시지')).toBe('기본 메시지');
    expect(getErrorMessage(fakeAxiosError({ message: '   ' }), '기본 메시지')).toBe('기본 메시지');
  });
});

describe('getBlobErrorMessage', () => {
  it('Blob 응답 본문을 JSON으로 파싱해 메시지를 꺼낸다', async () => {
    const blob = new Blob([JSON.stringify({ message: 'Excel 생성에 실패했습니다.' })], { type: 'application/json' });
    const error = fakeAxiosError(blob);
    await expect(getBlobErrorMessage(error)).resolves.toBe('Excel 생성에 실패했습니다.');
  });

  it('Blob 본문이 JSON이 아니면 기본 메시지로 대체한다', async () => {
    const blob = new Blob(['not json'], { type: 'text/plain' });
    const error = fakeAxiosError(blob);
    await expect(getBlobErrorMessage(error, '다운로드 실패')).resolves.toBe('다운로드 실패');
  });

  it('Blob이 아닌 일반 JSON 에러는 getErrorMessage와 동일하게 처리한다', async () => {
    const error = fakeAxiosError({ message: '사진을 찾을 수 없습니다.' });
    await expect(getBlobErrorMessage(error)).resolves.toBe('사진을 찾을 수 없습니다.');
  });
});
