'use client'

import { Accessory } from '@/lib/api'
import { Package, DollarSign, Box, AlertTriangle } from 'lucide-react'
import Link from 'next/link'
import Image from 'next/image'

interface AccessoryCardProps {
  accessory: Accessory
}

export function AccessoryCard({ accessory }: AccessoryCardProps) {
  const isLowStock = accessory.stock <= 5
  const isOutOfStock = accessory.stock === 0

  return (
    <Link href={`/accessories/${accessory.id}`}>
      <div className="card hover:shadow-lg transition-shadow cursor-pointer group">
        <div className="aspect-square w-full overflow-hidden rounded-lg bg-gray-100 relative">
          {accessory.imageUrl ? (
            <Image
              src={accessory.imageUrl}
              alt={accessory.name}
              fill
              className="object-cover group-hover:scale-105 transition-transform duration-200"
            />
          ) : (
            <div className="flex items-center justify-center h-full">
              <Package className="h-16 w-16 text-gray-400" />
            </div>
          )}
          
          {/* Stock Status Badge */}
          <div className="absolute top-2 right-2">
            {isOutOfStock ? (
              <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-error-100 text-error-800">
                <AlertTriangle className="h-3 w-3 mr-1" />
                Out of Stock
              </span>
            ) : isLowStock ? (
              <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-warning-100 text-warning-800">
                <AlertTriangle className="h-3 w-3 mr-1" />
                Low Stock
              </span>
            ) : (
              <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-success-100 text-success-800">
                In Stock
              </span>
            )}
          </div>
        </div>

        <div className="p-4">
          <div className="flex justify-between items-start mb-2">
            <h3 className="text-lg font-medium text-gray-900 line-clamp-1 group-hover:text-primary-600 transition-colors">
              {accessory.name}
            </h3>
            <span className="text-lg font-bold text-primary-600">
              ${accessory.price.toFixed(2)}
            </span>
          </div>

          <div className="space-y-1 text-sm text-gray-600">
            <div className="flex items-center">
              <Package className="h-4 w-4 mr-2 text-gray-400" />
              <span className="line-clamp-1">{accessory.brand.name}</span>
            </div>
            
            {accessory.type && (
              <div className="flex items-center">
                <Box className="h-4 w-4 mr-2 text-gray-400" />
                <span className="line-clamp-1">{accessory.type}</span>
              </div>
            )}
            
            <div className="flex items-center justify-between">
              <div className="flex items-center">
                <DollarSign className="h-4 w-4 mr-2 text-gray-400" />
                <span className={isLowStock ? 'text-warning-600 font-medium' : ''}>
                  Stock: {accessory.stock}
                </span>
              </div>
              
              <span className="text-xs text-gray-500 bg-gray-100 px-2 py-1 rounded">
                {accessory.category.name}
              </span>
            </div>
          </div>

          {accessory.description && (
            <p className="mt-3 text-sm text-gray-600 line-clamp-2">
              {accessory.description}
            </p>
          )}

          {accessory.sku && (
            <div className="mt-3 text-xs text-gray-500">
              SKU: {accessory.sku}
            </div>
          )}
        </div>
      </div>
    </Link>
  )
}
