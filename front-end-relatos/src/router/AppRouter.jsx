import { Routes, Route, Navigate } from 'react-router-dom'
import MainLayout from '../components/Layout/MainLayout'
import Landing from '../pages/Landing'
import Login from '../pages/Login'
import Catalog from '../pages/Catalog'
import DetailsBook from '../components/DetailsBook/DetailsBook.jsx' 
import Ayuda  from '../components/HelpCard/seccion_soporte.jsx'
import  TerminosYCondiciones from '../pages/terminosycondiciones.jsx'
import Checkout from '../components/Checkout/Checkout.jsx'
import CartPage from "../pages/CartPage.jsx";
export const AppRouter = ({ searchQuery, setSearchQuery, filters, setFilters, debouncedSearchQuery, cartCount, addToCart, cart, removeFromCart, clearCart, isCartOpen, setIsCartOpen }) => {
  return (
    <MainLayout 
      searchQuery={searchQuery} 
      setSearchQuery={setSearchQuery} 
      filters={filters}
      setFilters={setFilters}
      cartCount={cartCount}
      cart={cart}
      removeFromCart={removeFromCart}
      isCartOpen={isCartOpen}
      setIsCartOpen={setIsCartOpen}
    >
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route path="/login" element={<Login />} />
        <Route path="/helpCenter" element={<Ayuda />} />
        <Route path="/terminos-y-condiciones" element={<TerminosYCondiciones />} />
        
        <Route 
          path="/catalog" 
          element={<Catalog searchQuery={debouncedSearchQuery} filters={filters} addToCart={addToCart} />} 
        />
        
        <Route 
          path="/book/:id" 
          element={<DetailsBook addToCart={addToCart} />} 
        />

         <Route path="/checkout" element={<Checkout cart={cart} clearCart={clearCart}/>}/>
        
        <Route path="*" element={<Navigate to="/" replace />} />

        <Route 
          path="/cart" 
          element={<CartPage cart={cart} onRemove={removeFromCart} />} 
        />
      </Routes>
    </MainLayout>
  )
}
