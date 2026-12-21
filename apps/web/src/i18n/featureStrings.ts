import type { Locale } from './translations';

export interface FeatureStrings {
  // Compare Collage
  compareEntryBtn: string;
  compareTitle: string;
  compareHint: string;
  compareModeVertical: string;
  compareModeHorizontal: string;
  compareModeOverlay: string;
  wmMinimal: string;
  wmFilm: string;
  wmWashi: string;
  wmFullBleed: string;
  wmNone: string;
  compareReset: string;
  comparePickPhoto: string;
  compareTakePhoto: string;
  compareSaveBtn: string;
  compareOverlayAlpha: string;
  compareTapToImport: string;
  compareTapToOverlay: string;
  compareSavedToast: string;
  compareLoadFail: string;
  // Feedback & Review
  feedbackBtn: string;
  feedbackTitle: string;
  feedbackPlaceholder: string;
  feedbackSubmitBtn: string;
  feedbackSubmittedToast: string;
  feedbackCats: Record<string, string>;
  feedbackReviewTitle: string;
  feedbackReviewHint: string;
  feedbackEmpty: string;
  feedbackApproveBtn: string;
  feedbackDismissBtn: string;
  feedbackAnonymous: string;
  // Settings A2
  cloudSyncEyebrow: string;
  cloudConnected: string;
  localOfflineMode: string;
  syncNowBtn: string;
  syncingBtn: string;
  signOutBtn: string;
  signInSyncBtn: string;
  editLogsHint: string;
  githubRepoTitle: string;
  changelogTitle: string;
  changelogLatest: string;
  // Gallery & Collaborators
  galleryTitle: string;
  gallerySub: (done: number, total: number) => string;
  collabTitle: string;
  collabSub: string;
  tabGallery: string;
  tabCollab: string;
  filterAll: (n: number) => string;
  filterUploaded: (n: number) => string;
  filterMissing: (n: number) => string;
  allCategories: string;
  searchSpotPlaceholder: string;
  photosCount: (n: number) => string;
  missingPhotoBadge: string;
  uploadBtn: string;
  pendingRequests: (n: number) => string;
  approveBtn: string;
  rejectBtn: string;
  directAddCollab: string;
  collabEmailPlaceholder: string;
  collabNotePlaceholder: string;
  addBtn: string;
  currentMembers: (n: number) => string;
  devBadgeShort: string;
  editorBadgeShort: string;
  // Favorites & Profile
  footprintPosterBtn: string;
  manageCollabBtn: string;
}

const FEATURE_STRINGS: Record<Locale, FeatureStrings> = {
  zh: {
    compareEntryBtn: '圣地对比拼图',
    compareTitle: '圣地实景对比拼图',
    compareHint: '双指缩放拖动对齐',
    compareModeVertical: '上下',
    compareModeHorizontal: '左右',
    compareModeOverlay: '叠图',
    wmMinimal: '极简白框',
    wmFilm: '35mm 胶片',
    wmWashi: '和纸印章',
    wmFullBleed: '满幅浮层',
    wmNone: '无水印',
    compareReset: '重置',
    comparePickPhoto: '相册导入照片',
    compareTakePhoto: '现场拍一张',
    compareSaveBtn: '保存高清对比拼图',
    compareOverlayAlpha: '原图叠层',
    compareTapToImport: '点击导入你的实景照片',
    compareTapToOverlay: '先导入你的实景照以叠加原图',
    compareSavedToast: '高清对比拼图已保存！',
    compareLoadFail: '读取照片失败，请重试',
    feedbackBtn: '勘误 / 闭店反馈',
    feedbackTitle: '点位勘误 / 闭店反馈',
    feedbackPlaceholder: '补充说明（如：已永久闭店、周三定休、位置偏移等）',
    feedbackSubmitBtn: '提交反馈',
    feedbackSubmittedToast: '感谢反馈！开发者审核后会尽快更新',
    feedbackCats: {
      closed_permanently: '已闭店/停业',
      hours_changed: '营业/定休变动',
      wrong_location: '坐标偏移',
      moved_or_coord: '坐标偏移/搬迁',
      standee_changed: '立牌/布置变动',
      wrong_photo: '图片有误',
      other: '其他建议'
    },
    feedbackReviewTitle: '点位勘误反馈审核',
    feedbackReviewHint: '处理用户提交的闭店、定休与坐标纠错',
    feedbackEmpty: '暂无用户勘误反馈',
    feedbackApproveBtn: '标记已采纳',
    feedbackDismissBtn: '忽略',
    feedbackAnonymous: '匿名旅人',
    cloudSyncEyebrow: 'SUPABASE 云同步',
    cloudConnected: '已连接',
    localOfflineMode: '当前为本地离线模式',
    syncNowBtn: '立即同步云端',
    syncingBtn: '同步中…',
    signOutBtn: '退出',
    signInSyncBtn: '登录同步打卡与收藏',
    editLogsHint: '查看协作者对点位图库与坐标的修改记录',
    githubRepoTitle: 'GitHub 开源仓库',
    changelogTitle: '更新日志',
    changelogLatest: '最新',
    galleryTitle: '全站图库管理',
    gallerySub: (done, total) => `已上传高清图 ${done} / ${total} 处 · 点击点位即可加图/改图`,
    collabTitle: '协作者与申请管理',
    collabSub: '审核协作者申请，或通过邮箱直接授权与移除',
    tabGallery: '图库管理',
    tabCollab: '协作者管理',
    filterAll: (n) => `全部 (${n})`,
    filterUploaded: (n) => `已传图 (${n})`,
    filterMissing: (n) => `待补图 (${n})`,
    allCategories: '全部分类',
    searchSpotPlaceholder: '搜索点位名称、日语名或卡面…',
    photosCount: (n) => `${n} 张`,
    missingPhotoBadge: '待补图',
    uploadBtn: '传图',
    pendingRequests: (n) => `待审核申请 (${n})`,
    approveBtn: '通过授权',
    rejectBtn: '拒绝',
    directAddCollab: '直接添加协作者',
    collabEmailPlaceholder: '对方登录邮箱（例如 xxx@gmail.com）',
    collabNotePlaceholder: '备注（可选）',
    addBtn: '添加',
    currentMembers: (n) => `当前成员 (${n})`,
    devBadgeShort: '开发者',
    editorBadgeShort: '协作者',
    footprintPosterBtn: '足迹海报',
    manageCollabBtn: '管理协作者'
  },
  ja: {
    compareEntryBtn: '聖地比較コラージュ',
    compareTitle: '聖地巡礼 比較コラージュ',
    compareHint: 'ピンチ拡大・ドラッグ位置調整',
    compareModeVertical: '上下',
    compareModeHorizontal: '左右',
    compareModeOverlay: '重ね',
    wmMinimal: 'ミニマル白枠',
    wmFilm: '35mm フィルム',
    wmWashi: '和紙スタンプ',
    wmFullBleed: 'フルブリード',
    wmNone: '透かしなし',
    compareReset: 'リセット',
    comparePickPhoto: '写真を選ぶ',
    compareTakePhoto: 'カメラで撮影',
    compareSaveBtn: '高画質コラージュを保存',
    compareOverlayAlpha: '原画透過',
    compareTapToImport: 'タップして現地写真を追加',
    compareTapToOverlay: '現地写真を読み込んで重ね比較',
    compareSavedToast: '高画質コラージュを保存しました！',
    compareLoadFail: '写真の読み込みに失敗しました',
    feedbackBtn: '情報修正・閉店報告',
    feedbackTitle: 'スポット情報修正・閉店報告',
    feedbackPlaceholder: '詳細を記入（例：閉店済み、水曜定休、位置ズレなど）',
    feedbackSubmitBtn: '報告を送信',
    feedbackSubmittedToast: 'ご報告ありがとうございます！確認後に更新します',
    feedbackCats: {
      closed_permanently: '閉店・営業終了',
      hours_changed: '営業時間・定休変更',
      wrong_location: '座標ズレ',
      moved_or_coord: '座標ズレ・移転',
      standee_changed: 'パネル・展示変更',
      wrong_photo: '画像の誤り',
      other: 'その他'
    },
    feedbackReviewTitle: 'スポット修正報告の審査',
    feedbackReviewHint: 'ユーザーからの閉店・営業時間・座標の報告を確認',
    feedbackEmpty: '未対応の修正報告はありません',
    feedbackApproveBtn: '対応済みにする',
    feedbackDismissBtn: '却下',
    feedbackAnonymous: '匿名ユーザー',
    cloudSyncEyebrow: 'SUPABASE クラウド同期',
    cloudConnected: '接続済み',
    localOfflineMode: 'ローカルオフラインモード',
    syncNowBtn: '今すぐ同期',
    syncingBtn: '同期中…',
    signOutBtn: 'ログアウト',
    signInSyncBtn: 'ログインして同期する',
    editLogsHint: '編集者による画像・座標の更新履歴を確認',
    githubRepoTitle: 'GitHub リポジトリ',
    changelogTitle: '更新履歴',
    changelogLatest: '最新',
    galleryTitle: '全体ギャラリー管理',
    gallerySub: (done, total) => `画像登録済み ${done} / ${total} 件 · タップして編集`,
    collabTitle: '編集者・申請管理',
    collabSub: '編集者申請の承認、またはメールで直接権限付与・解除',
    tabGallery: 'ギャラリー',
    tabCollab: '編集者管理',
    filterAll: (n) => `すべて (${n})`,
    filterUploaded: (n) => `登録済 (${n})`,
    filterMissing: (n) => `未登録 (${n})`,
    allCategories: 'すべて',
    searchSpotPlaceholder: 'スポット名・カード名で検索…',
    photosCount: (n) => `${n} 枚`,
    missingPhotoBadge: '未登録',
    uploadBtn: '追加',
    pendingRequests: (n) => `承認待ち申請 (${n})`,
    approveBtn: '承認する',
    rejectBtn: '却下',
    directAddCollab: '編集者を直接追加',
    collabEmailPlaceholder: 'ログインメールアドレス（例：xxx@gmail.com）',
    collabNotePlaceholder: 'メモ（任意）',
    addBtn: '追加',
    currentMembers: (n) => `現在のメンバー (${n})`,
    devBadgeShort: '開発者',
    editorBadgeShort: '編集者',
    footprintPosterBtn: '巡礼ポスター',
    manageCollabBtn: '編集者管理'
  },
  en: {
    compareEntryBtn: 'Compare Collage',
    compareTitle: 'Pilgrimage Compare Collage',
    compareHint: 'Pinch to zoom & drag to align',
    compareModeVertical: 'Stack',
    compareModeHorizontal: 'Split',
    compareModeOverlay: 'Blend',
    wmMinimal: 'Minimal',
    wmFilm: '35mm Film',
    wmWashi: 'Washi Seal',
    wmFullBleed: 'Full Bleed',
    wmNone: 'Clean',
    compareReset: 'Reset',
    comparePickPhoto: 'Import Photo',
    compareTakePhoto: 'Take Photo',
    compareSaveBtn: 'Save HD Collage',
    compareOverlayAlpha: 'Ref Opacity',
    compareTapToImport: 'Tap to import your photo',
    compareTapToOverlay: 'Import photo to blend with ref',
    compareSavedToast: 'HD comparison collage saved!',
    compareLoadFail: 'Failed to load photo, please retry',
    feedbackBtn: 'Report / Closure',
    feedbackTitle: 'Spot Correction / Closure',
    feedbackPlaceholder: 'Details (e.g. permanently closed, Wed closed, wrong pin…)',
    feedbackSubmitBtn: 'Submit Report',
    feedbackSubmittedToast: 'Thanks! We will review and update soon.',
    feedbackCats: {
      closed_permanently: 'Permanently Closed',
      hours_changed: 'Hours / Closed Days',
      wrong_location: 'Wrong Pin',
      moved_or_coord: 'Moved / Wrong Pin',
      standee_changed: 'Display Changed',
      wrong_photo: 'Wrong Photo',
      other: 'Other'
    },
    feedbackReviewTitle: 'Spot Feedback Review',
    feedbackReviewHint: 'Review user closure, hours & location reports',
    feedbackEmpty: 'No feedback reports yet',
    feedbackApproveBtn: 'Resolve',
    feedbackDismissBtn: 'Dismiss',
    feedbackAnonymous: 'Anonymous',
    cloudSyncEyebrow: 'SUPABASE CLOUD SYNC',
    cloudConnected: 'Connected',
    localOfflineMode: 'Local Offline Mode',
    syncNowBtn: 'Sync Now',
    syncingBtn: 'Syncing…',
    signOutBtn: 'Sign Out',
    signInSyncBtn: 'Sign in to sync check-ins',
    editLogsHint: 'View collaborator photo & coordinate edits',
    githubRepoTitle: 'GitHub Repository',
    changelogTitle: 'Changelog',
    changelogLatest: 'Latest',
    galleryTitle: 'Global Gallery Manager',
    gallerySub: (done, total) => `${done} / ${total} spots with HD photos · Tap to edit`,
    collabTitle: 'Collaborators & Requests',
    collabSub: 'Approve requests or invite collaborators by email',
    tabGallery: 'Gallery',
    tabCollab: 'Team',
    filterAll: (n) => `All (${n})`,
    filterUploaded: (n) => `Uploaded (${n})`,
    filterMissing: (n) => `Missing (${n})`,
    allCategories: 'All',
    searchSpotPlaceholder: 'Search spot name or card…',
    photosCount: (n) => `${n} img`,
    missingPhotoBadge: 'Missing',
    uploadBtn: 'Upload',
    pendingRequests: (n) => `Pending Requests (${n})`,
    approveBtn: 'Approve',
    rejectBtn: 'Reject',
    directAddCollab: 'Add Collaborator Directly',
    collabEmailPlaceholder: 'Login email (e.g. xxx@gmail.com)',
    collabNotePlaceholder: 'Note (optional)',
    addBtn: 'Add',
    currentMembers: (n) => `Members (${n})`,
    devBadgeShort: 'Owner',
    editorBadgeShort: 'Editor',
    footprintPosterBtn: 'Poster',
    manageCollabBtn: 'Team'
  },
  ko: {
    compareEntryBtn: '성지 비교 콜라주',
    compareTitle: '성지순례 비교 콜라주',
    compareHint: '핀치 확대·드래그로 구도 정렬',
    compareModeVertical: '상하',
    compareModeHorizontal: '좌우',
    compareModeOverlay: '겹침',
    wmMinimal: '미니멀',
    wmFilm: '35mm 필름',
    wmWashi: '화지 도장',
    wmFullBleed: '풀블리드',
    wmNone: '워터마크 없음',
    compareReset: '초기화',
    comparePickPhoto: '앨범에서 선택',
    compareTakePhoto: '카메라 촬영',
    compareSaveBtn: '고화질 콜라주 저장',
    compareOverlayAlpha: '원본 투명도',
    compareTapToImport: '탭하여 현장 사진 불러오기',
    compareTapToOverlay: '현장 사진을 불러와 겹쳐 비교',
    compareSavedToast: '고화질 비교 콜라주가 저장되었습니다!',
    compareLoadFail: '사진을 불러오지 못했습니다',
    feedbackBtn: '오류·폐점 제보',
    feedbackTitle: '스팟 오류·폐점 제보',
    feedbackPlaceholder: '상세 내용 (예: 폐점, 수요일 휴무, 위치 오차 등)',
    feedbackSubmitBtn: '제보 제출',
    feedbackSubmittedToast: '제보 감사합니다! 확인 후 업데이트하겠습니다.',
    feedbackCats: {
      closed_permanently: '폐점 / 영업 종료',
      hours_changed: '영업시간·휴무 변경',
      wrong_location: '좌표 오차',
      moved_or_coord: '좌표 오차 / 이전',
      standee_changed: '등신대·전시 변경',
      wrong_photo: '사진 오류',
      other: '기타'
    },
    feedbackReviewTitle: '스팟 제보 검토',
    feedbackReviewHint: '사용자가 제보한 폐점·영업시간·좌표 오류 검토',
    feedbackEmpty: '접수된 제보가 없습니다',
    feedbackApproveBtn: '반영 완료',
    feedbackDismissBtn: '무시',
    feedbackAnonymous: '익명 사용자',
    cloudSyncEyebrow: 'SUPABASE 클라우드 동기화',
    cloudConnected: '연결됨',
    localOfflineMode: '로컬 오프라인 모드',
    syncNowBtn: '지금 동기화',
    syncingBtn: '동기화 중…',
    signOutBtn: '로그아웃',
    signInSyncBtn: '로그인하여 기록 동기화',
    editLogsHint: '협업자의 사진 및 좌표 수정 이력 보기',
    githubRepoTitle: 'GitHub 저장소',
    changelogTitle: '업데이트 내역',
    changelogLatest: '최신',
    galleryTitle: '전체 갤러리 관리',
    gallerySub: (done, total) => `고화질 사진 ${done} / ${total}곳 등록 · 탭하여 편집`,
    collabTitle: '협업자 및 신청 관리',
    collabSub: '협업자 신청 승인 또는 이메일로 직접 권한 부여·해제',
    tabGallery: '갤러리',
    tabCollab: '협업자',
    filterAll: (n) => `전체 (${n})`,
    filterUploaded: (n) => `등록됨 (${n})`,
    filterMissing: (n) => `미등록 (${n})`,
    allCategories: '전체',
    searchSpotPlaceholder: '스팟 이름 또는 카드명 검색…',
    photosCount: (n) => `${n}장`,
    missingPhotoBadge: '미등록',
    uploadBtn: '업로드',
    pendingRequests: (n) => `승인 대기 신청 (${n})`,
    approveBtn: '승인',
    rejectBtn: '거절',
    directAddCollab: '협업자 직접 추가',
    collabEmailPlaceholder: '로그인 이메일 (예: xxx@gmail.com)',
    collabNotePlaceholder: '메모 (선택)',
    addBtn: '추가',
    currentMembers: (n) => `현재 멤버 (${n})`,
    devBadgeShort: '개발자',
    editorBadgeShort: '협업자',
    footprintPosterBtn: '순례 포스터',
    manageCollabBtn: '협업자 관리'
  }
};

export function getFeatureStrings(locale: Locale): FeatureStrings {
  return FEATURE_STRINGS[locale] ?? FEATURE_STRINGS.zh;
}
