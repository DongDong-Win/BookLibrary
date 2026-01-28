// 图书分类配置
export const BOOK_CATEGORIES = [
  { label: '文学类', value: '文学类' },
  { label: '社科类', value: '社科类' },
  { label: '经管类', value: '经管类' },
  { label: '生活类', value: '生活类' },
  { label: '科技类', value: '科技类' },
  { label: '教育类', value: '教育类' },
  { label: '艺术类', value: '艺术类' },
  { label: '少儿类', value: '少儿类' }
]

// 带全部选项的分类列表
export const CATEGORIES_WITH_ALL = [
  { label: '全部', value: '' },
  ...BOOK_CATEGORIES
]