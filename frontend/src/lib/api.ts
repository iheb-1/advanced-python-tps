import axios from 'axios'

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api'

export interface Brand {
  id: number
  name: string
  description?: string
  websiteUrl?: string
  contactEmail?: string
}

export interface Category {
  id: number
  name: string
  description?: string
}

export interface Accessory {
  id: number
  name: string
  price: number
  stock: number
  description?: string
  type?: string
  color?: string
  material?: string
  weightGrams?: number
  imageUrl?: string
  sku?: string
  createdAt: string
  updatedAt: string
  brand: Brand
  category: Category
}

export interface CreateAccessoryRequest {
  name: string
  price: number
  stock: number
  description?: string
  type?: string
  color?: string
  material?: string
  weightGrams?: number
  imageUrl?: string
  sku?: string
  brandId: number
  categoryId: number
}

export interface UpdateAccessoryRequest extends Partial<CreateAccessoryRequest> {}

export interface CreateBrandRequest {
  name: string
  description?: string
  websiteUrl?: string
  contactEmail?: string
}

export interface CreateCategoryRequest {
  name: string
  description?: string
}

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 404) {
      throw new Error('Resource not found')
    } else if (error.response?.status === 422) {
      throw new Error('Validation error: ' + (error.response.data?.message || 'Invalid data'))
    } else if (error.response?.status >= 500) {
      throw new Error('Server error. Please try again later.')
    } else if (error.code === 'ECONNABORTED') {
      throw new Error('Connection timeout. Please check your network.')
    } else {
      throw new Error(error.message || 'An unexpected error occurred')
    }
  }
)

// Accessories API
export const accessoriesApi = {
  getAll: (page = 0, size = 20, sortBy = 'id', sortDir = 'asc') =>
    api.get<{ content: Accessory[]; totalElements: number; totalPages: number }>(
      `/accessories?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`
    ),
  
  getAllList: () => api.get<Accessory[]>('/accessories/all'),
  
  getById: (id: number) => api.get<Accessory>(`/accessories/${id}`),
  
  getByBrand: (brandId: number) => api.get<Accessory[]>(`/accessories/brand/${brandId}`),
  
  getByCategory: (categoryId: number) => api.get<Accessory[]>(`/accessories/category/${categoryId}`),
  
  getByBrandAndCategory: (brandId: number, categoryId: number) =>
    api.get<Accessory[]>(`/accessories/brand/${brandId}/category/${categoryId}`),
  
  search: (name: string) => api.get<Accessory[]>(`/accessories/search?name=${encodeURIComponent(name)}`),
  
  getLowStockItems: (threshold = 10) => api.get<Accessory[]>(`/accessories/low-stock?threshold=${threshold}`),
  
  getByPriceRange: (minPrice: number, maxPrice: number) =>
    api.get<Accessory[]>(`/accessories/price-range?minPrice=${minPrice}&maxPrice=${maxPrice}`),
  
  getByType: (type: string) => api.get<Accessory[]>(`/accessories/type/${encodeURIComponent(type)}`),
  
  getOutOfStockItems: () => api.get<Accessory[]>('/accessories/out-of-stock'),
  
  create: (data: CreateAccessoryRequest) => api.post<Accessory>('/accessories', data),
  
  update: (id: number, data: UpdateAccessoryRequest) => api.put<Accessory>(`/accessories/${id}`, data),
  
  delete: (id: number) => api.delete(`/accessories/${id}`),
  
  exists: (id: number) => api.get<boolean>(`/accessories/${id}/exists`),
  
  existsBySku: (sku: string) => api.get<boolean>(`/accessories/sku/${sku}/exists`),
  
  countByBrand: (brandId: number) => api.get<number>(`/accessories/brand/${brandId}/count`),
  
  countByCategory: (categoryId: number) => api.get<number>(`/accessories/category/${categoryId}/count`),
}

// Brands API
export const brandsApi = {
  getAll: () => api.get<Brand[]>('/brands'),
  
  getById: (id: number) => api.get<Brand>(`/brands/${id}`),
  
  getByName: (name: string) => api.get<Brand>(`/brands/name/${encodeURIComponent(name)}`),
  
  search: (name: string) => api.get<Brand[]>(`/brands/search?name=${encodeURIComponent(name)}`),
  
  create: (data: CreateBrandRequest) => api.post<Brand>('/brands', data),
  
  update: (id: number, data: Partial<CreateBrandRequest>) => api.put<Brand>(`/brands/${id}`, data),
  
  delete: (id: number) => api.delete(`/brands/${id}`),
  
  exists: (id: number) => api.get<boolean>(`/brands/${id}/exists`),
}

// Categories API
export const categoriesApi = {
  getAll: () => api.get<Category[]>('/categories'),
  
  getById: (id: number) => api.get<Category>(`/categories/${id}`),
  
  getByName: (name: string) => api.get<Category>(`/categories/name/${encodeURIComponent(name)}`),
  
  search: (name: string) => api.get<Category[]>(`/categories/search?name=${encodeURIComponent(name)}`),
  
  create: (data: CreateCategoryRequest) => api.post<Category>('/categories', data),
  
  update: (id: number, data: Partial<CreateCategoryRequest>) => api.put<Category>(`/categories/${id}`, data),
  
  delete: (id: number) => api.delete(`/categories/${id}`),
  
  exists: (id: number) => api.get<boolean>(`/categories/${id}/exists`),
}

// Convenience exports
export const api = {
  getAccessories: () => accessoriesApi.getAllList(),
  getBrands: () => brandsApi.getAll(),
  getCategories: () => categoriesApi.getAll(),
  getLowStockItems: (threshold?: number) => accessoriesApi.getLowStockItems(threshold),
  searchAccessories: (name: string) => accessoriesApi.search(name),
  // Add other convenience methods as needed
}

export default api
