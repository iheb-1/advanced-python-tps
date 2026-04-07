'use client'

import { useState } from 'react'
import { Search, Package, Tag, Building, TrendingUp, AlertTriangle } from 'lucide-react'
import Link from 'next/link'
import { useQuery } from 'react-query'
import { api } from '@/lib/api'
import { AccessoryCard } from '@/components/AccessoryCard'
import { StatsCard } from '@/components/StatsCard'
import { SearchBar } from '@/components/SearchBar'

export default function HomePage() {
  const [searchTerm, setSearchTerm] = useState('')
  
  const { data: accessories, isLoading: accessoriesLoading } = useQuery(
    ['accessories'],
    () => api.getAccessories(),
    {
      select: (data) => data.slice(0, 6), // Show only first 6 accessories
    }
  )

  const { data: brands } = useQuery('brands', () => api.getBrands())
  const { data: categories } = useQuery('categories', () => api.getCategories())
  const { data: lowStockItems } = useQuery(
    'lowStockItems',
    () => api.getLowStockItems(5),
    {
      refetchInterval: 30000, // Refresh every 30 seconds
    }
  )

  const filteredAccessories = accessories?.filter(accessory =>
    accessory.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    accessory.type?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    accessory.brand.name.toLowerCase().includes(searchTerm.toLowerCase())
  ) || []

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow-sm border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center py-6">
            <div className="flex items-center">
              <Package className="h-8 w-8 text-primary-600 mr-3" />
              <h1 className="text-2xl font-bold text-gray-900">
                Phone Accessories Management
              </h1>
            </div>
            <nav className="flex space-x-4">
              <Link
                href="/accessories"
                className="text-gray-600 hover:text-primary-600 px-3 py-2 rounded-md text-sm font-medium"
              >
                Accessories
              </Link>
              <Link
                href="/brands"
                className="text-gray-600 hover:text-primary-600 px-3 py-2 rounded-md text-sm font-medium"
              >
                Brands
              </Link>
              <Link
                href="/categories"
                className="text-gray-600 hover:text-primary-600 px-3 py-2 rounded-md text-sm font-medium"
              >
                Categories
              </Link>
            </nav>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Search Bar */}
        <div className="mb-8">
          <SearchBar
            value={searchTerm}
            onChange={setSearchTerm}
            placeholder="Search accessories by name, type, or brand..."
          />
        </div>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <StatsCard
            title="Total Accessories"
            value={accessories?.length || 0}
            icon={Package}
            color="blue"
          />
          <StatsCard
            title="Brands"
            value={brands?.length || 0}
            icon={Building}
            color="green"
          />
          <StatsCard
            title="Categories"
            value={categories?.length || 0}
            icon={Tag}
            color="purple"
          />
          <StatsCard
            title="Low Stock Items"
            value={lowStockItems?.length || 0}
            icon={AlertTriangle}
            color="orange"
            trend={lowStockItems && lowStockItems.length > 0 ? 'warning' : 'normal'}
          />
        </div>

        {/* Low Stock Alert */}
        {lowStockItems && lowStockItems.length > 0 && (
          <div className="bg-warning-50 border border-warning-200 rounded-lg p-4 mb-8">
            <div className="flex items-center">
              <AlertTriangle className="h-5 w-5 text-warning-600 mr-2" />
              <h3 className="text-lg font-medium text-warning-800">
                Low Stock Alert
              </h3>
            </div>
            <p className="mt-2 text-warning-700">
              {lowStockItems.length} items are running low on stock. 
              <Link href="/accessories?filter=low-stock" className="ml-1 text-warning-800 underline hover:text-warning-900">
                View items
              </Link>
            </p>
          </div>
        )}

        {/* Recent Accessories */}
        <div className="mb-8">
          <div className="flex justify-between items-center mb-6">
            <h2 className="text-xl font-semibold text-gray-900">
              Recent Accessories
            </h2>
            <Link
              href="/accessories"
              className="text-primary-600 hover:text-primary-800 text-sm font-medium"
            >
              View all →
            </Link>
          </div>

          {accessoriesLoading ? (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {[...Array(6)].map((_, i) => (
                <div key={i} className="animate-pulse">
                  <div className="bg-gray-200 h-48 rounded-lg mb-4"></div>
                  <div className="h-4 bg-gray-200 rounded w-3/4 mb-2"></div>
                  <div className="h-4 bg-gray-200 rounded w-1/2"></div>
                </div>
              ))}
            </div>
          ) : filteredAccessories.length > 0 ? (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {filteredAccessories.map((accessory) => (
                <AccessoryCard key={accessory.id} accessory={accessory} />
              ))}
            </div>
          ) : (
            <div className="text-center py-12">
              <Package className="mx-auto h-12 w-12 text-gray-400" />
              <h3 className="mt-2 text-sm font-medium text-gray-900">No accessories found</h3>
              <p className="mt-1 text-sm text-gray-500">
                {searchTerm ? 'Try adjusting your search terms.' : 'Get started by adding your first accessory.'}
              </p>
              <div className="mt-6">
                <Link
                  href="/accessories/new"
                  className="btn-primary"
                >
                  Add Accessory
                </Link>
              </div>
            </div>
          )}
        </div>

        {/* Quick Actions */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <Link
            href="/accessories/new"
            className="card hover:shadow-md transition-shadow cursor-pointer"
          >
            <div className="card-content text-center">
              <Package className="mx-auto h-12 w-12 text-primary-600 mb-4" />
              <h3 className="text-lg font-medium text-gray-900 mb-2">
                Add New Accessory
              </h3>
              <p className="text-sm text-gray-500">
                Add a new phone accessory to your inventory
              </p>
            </div>
          </Link>

          <Link
            href="/brands/new"
            className="card hover:shadow-md transition-shadow cursor-pointer"
          >
            <div className="card-content text-center">
              <Building className="mx-auto h-12 w-12 text-green-600 mb-4" />
              <h3 className="text-lg font-medium text-gray-900 mb-2">
                Add New Brand
              </h3>
              <p className="text-sm text-gray-500">
                Register a new brand in the system
              </p>
            </div>
          </Link>

          <Link
            href="/categories/new"
            className="card hover:shadow-md transition-shadow cursor-pointer"
          >
            <div className="card-content text-center">
              <Tag className="mx-auto h-12 w-12 text-purple-600 mb-4" />
              <h3 className="text-lg font-medium text-gray-900 mb-2">
                Add New Category
              </h3>
              <p className="text-sm text-gray-500">
                Create a new category for accessories
              </p>
            </div>
          </Link>
        </div>
      </main>
    </div>
  )
}
