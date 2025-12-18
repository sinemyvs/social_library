#!/bin/bash

# Frontend projesi oluşturma scripti

echo "🚀 Library Platform Frontend kurulumu başlatılıyor..."

# React + TypeScript + Vite projesi oluştur
npm create vite@latest library-platform-frontend -- --template react-ts

cd library-platform-frontend

echo "📦 Bağımlılıklar yükleniyor..."

# Temel bağımlılıklar
npm install

# API ve routing
npm install axios react-router-dom

# State management
npm install @tanstack/react-query zustand

# Form handling
npm install react-hook-form @hookform/resolvers zod

# UI ve utilities
npm install react-hot-toast date-fns react-icons

# Tailwind CSS
npm install -D tailwindcss postcss autoprefixer
npx tailwindcss init -p

echo "✅ Kurulum tamamlandı!"
echo "📝 Şimdi FRONTEND_REHBER.md dosyasındaki adımları takip edin."






