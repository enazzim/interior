import { Link, useLocation, useNavigate } from 'react-router-dom';
import { LayoutDashboard, FileSpreadsheet, FolderGit2, HardDrive, Settings, Moon, Sun, LogOut, User, X, BarChart3, History } from 'lucide-react';
import { useState, useEffect } from 'react';

const MENU_ITEMS = [
  { path: '/', label: '대시보드', icon: <LayoutDashboard size={20} /> },
  { path: '/analytics', label: '상세 경영 지표', icon: <BarChart3 size={20} /> },
  { path: '/projects', label: '현장 목록 관리', icon: <FolderGit2 size={20} /> },
  { path: '/settlements', label: '정산 및 매입 관리', icon: <FileSpreadsheet size={20} /> },
  { path: '/settlement-history', label: '현장 이력 현황', icon: <History size={20} /> },
  { path: '/master', label: '마스터 데이터 관리', icon: <HardDrive size={20} /> },
  { path: '/settings', label: '시스템 설정', icon: <Settings size={20} /> },
];


import { checkServerSessionApi } from '../../api/userApi';

export default function Sidebar({ isMobileOpen, onClose }: { isMobileOpen?: boolean; onClose?: () => void }) {
  const location = useLocation();
  const navigate = useNavigate();
  const [theme, setTheme] = useState<'light' | 'dark'>('light');
  const [currentUser, setCurrentUser] = useState<any>(null);

  useEffect(() => {
    const savedTheme = localStorage.getItem('theme');
    const isDarkMode = savedTheme === 'dark' || (!savedTheme && window.matchMedia('(prefers-color-scheme: dark)').matches);
    
    if (isDarkMode) {
      setTheme('dark');
      document.documentElement.setAttribute('data-theme', 'dark');
    }

    const userStr = localStorage.getItem('currentUser');
    const loginTimestampStr = localStorage.getItem('loginTimestamp');
    const savedBootId = localStorage.getItem('serverBootId');

    if (!userStr) {
      navigate('/login');
      return;
    }

    // 1. 8시간 세션 타임아웃 검증 (8시간 = 28,800,000ms)
    const SESSION_TIMEOUT_MS = 8 * 60 * 60 * 1000;
    let expiryTimer: ReturnType<typeof setTimeout> | undefined;
    let expiryBackupInterval: ReturnType<typeof setInterval> | undefined;

    if (loginTimestampStr) {
      const loginTimestamp = Number(loginTimestampStr);
      const remaining = SESSION_TIMEOUT_MS - (Date.now() - loginTimestamp);
      if (remaining <= 0) {
        alert('로그인 세션 만료 시간이 지났습니다 (8시간). 다시 로그인해 주세요.');
        handleLogout();
        return;
      }

      // 능동 감시: 이 화면에 아무 조작 없이 머물러 있어도(다른 API 호출이 없어도) 만료 시각에 자동 로그아웃된다.
      const expireNow = () => {
        alert('로그인 세션이 만료되었습니다 (8시간). 다시 로그인해 주세요.');
        handleLogout();
      };
      expiryTimer = setTimeout(expireNow, remaining);
      // setTimeout은 브라우저가 백그라운드 탭을 절전 처리할 때 지연될 수 있으므로 1분 간격으로 재확인한다.
      expiryBackupInterval = setInterval(() => {
        if (Date.now() - loginTimestamp >= SESSION_TIMEOUT_MS) {
          expireNow();
        }
      }, 60 * 1000);
    }

    try {
      setCurrentUser(JSON.parse(userStr));
    } catch (e) {
      console.error(e);
    }

    // 2. 백엔드 서버 재부팅/재빌드 감지 (서버 재기동 시 bootId가 변경됨)
    checkServerSessionApi()
      .then((sessionInfo) => {
        if (sessionInfo && sessionInfo.bootId) {
          if (savedBootId && savedBootId !== 'legacy' && savedBootId !== sessionInfo.bootId) {
            alert('백엔드 서버가 재시작되어 로그인 세션이 초기화되었습니다. 다시 로그인해 주세요.');
            handleLogout();
            return;
          }
          localStorage.setItem('serverBootId', sessionInfo.bootId);
        }
      })
      .catch((err) => {
        console.warn('서버 세션 상태 검증 실패:', err);
      });

    return () => {
      if (expiryTimer) clearTimeout(expiryTimer);
      if (expiryBackupInterval) clearInterval(expiryBackupInterval);
    };
  }, []);

  const handleLogout = () => {
    localStorage.removeItem('currentUser');
    localStorage.removeItem('authToken');
    localStorage.removeItem('loginTimestamp');
    localStorage.removeItem('serverBootId');
    navigate('/login');
  };

  const toggleTheme = () => {
    const newTheme = theme === 'light' ? 'dark' : 'light';
    setTheme(newTheme);
    document.documentElement.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme);
  };

  return (
    <aside className={`glass-panel ${isMobileOpen ? 'mobile-active' : ''}`} style={{ width: '280px', minWidth: '280px', padding: '2rem', display: 'flex', flexDirection: 'column', gap: '1.5rem', position: 'sticky', top: '1rem', height: 'calc(100vh - 2rem)', overflowY: 'auto' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--accent-color)', marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            PRODEV ERP
          </h2>
          <p className="text-muted">Premium Interior System</p>
        </div>
        <button 
          className="mobile-close-btn"
          onClick={onClose}
          style={{
            display: 'none',
            background: 'transparent',
            border: 'none',
            color: 'var(--text-primary)',
            cursor: 'pointer',
            padding: '4px'
          }}
        >
          <X size={24} />
        </button>
      </div>

      <nav style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', marginTop: '1rem' }}>
        {MENU_ITEMS.map((item) => {
          const isActive = location.pathname === item.path || (item.path !== '/' && location.pathname.startsWith(item.path));
          return (
            <Link 
              key={item.path} 
              to={item.path}
              onClick={onClose}
              style={{
                display: 'flex', alignItems: 'center', gap: '0.75rem',
                padding: '0.75rem 1rem', borderRadius: '8px', 
                textDecoration: 'none',
                background: isActive ? 'var(--accent-color)' : 'transparent',
                color: isActive ? '#fff' : 'var(--text-primary)',
                fontWeight: isActive ? 600 : 400,
                transition: 'all 0.2s ease-in-out'
              }}
            >
              {item.icon}
              {item.label}
            </Link>
          );
        })}
      </nav>

      {/* 사용자 정보 및 로그아웃 버튼 */}
      {currentUser && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', padding: '0.75rem 0', borderTop: '1px solid var(--border-color)', marginTop: 'auto' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.85rem' }}>
            <User size={16} style={{ color: 'var(--accent-color)' }} />
            <span style={{ fontWeight: 600 }}>{currentUser.username}님</span>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>({currentUser.role})</span>
          </div>
          <button 
            className="btn" 
            style={{ width: '100%', background: 'rgba(239, 68, 68, 0.1)', color: '#ef4444', border: '1px solid rgba(239, 68, 68, 0.2)', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', fontSize: '0.85rem', padding: '0.5rem' }}
            onClick={handleLogout}
          >
            <LogOut size={16} /> 로그아웃
          </button>
        </div>
      )}

      {/* 테마 스위치 버튼 */}
      <div style={{ marginTop: currentUser ? '0' : 'auto' }}>
        <button className="btn" 
                style={{ width: '100%', background: 'var(--bg-primary)', color: 'var(--text-primary)', border: '1px solid var(--border-color)', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem' }}
                onClick={toggleTheme}>
          {theme === 'light' ? <><Moon size={18} /> 다크 모드로 전환</> : <><Sun size={18} /> 라이트 모드로 전환</>}
        </button>
      </div>
    </aside>
  );
}
