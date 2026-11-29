/**
 * QuickMart - Frontend EmailJS Order Receipt Service (React Native + TypeScript)
 * 
 * Instructions:
 * 1. Install @emailjs/react-native:
 *    npx expo install @emailjs/react-native
 * 
 * 2. Replace the placeholder constants below with your actual EmailJS credentials:
 *    - SERVICE_ID: From EmailJS Dashboard -> Email Services
 *    - TEMPLATE_ID: From EmailJS Dashboard -> Email Templates
 *    - PUBLIC_KEY: From EmailJS Dashboard -> Account -> API Keys -> Public Key
 */

import emailjs from '@emailjs/react-native';

// PLACEHOLDER API KEYS - Replace with your real EmailJS credentials
export const EMAILJS_CONFIG = {
  SERVICE_ID: 'YOUR_EMAILJS_SERVICE_ID', // e.g., 'service_quickmart'
  TEMPLATE_ID: 'YOUR_EMAILJS_TEMPLATE_ID', // e.g., 'template_order_receipt'
  PUBLIC_KEY: 'YOUR_EMAILJS_PUBLIC_KEY', // e.g., 'user_a1b2c3d4e5f6g7h8'
};

export interface OrderReceiptPayload {
  orderId: string;
  droneId: string;
  recipientEmail: string;
  deliveryMode: string;
  items: Array<{ name: string; quantity: number; price: number; weightKg: number }>;
  totalWeightKg: number;
  isHeavySurchargeApplied: boolean;
  weightSurcharge: number;
  subtotal: number;
  deliveryFee: number;
  total: number;
  etaMinutes: string;
}

/**
 * Triggers an automated Order Confirmation receipt email via EmailJS upon successful payment.
 */
export async function sendOrderReceiptEmail(payload: OrderReceiptPayload): Promise<{ success: boolean; message: string; error?: any }> {
  try {
    const itemsSummary = payload.items
      .map(i => `${i.name} (x${i.quantity}) - ₹${(i.price * i.quantity).toFixed(2)}`)
      .join('\n');

    const templateParams = {
      to_email: payload.recipientEmail,
      order_id: payload.orderId,
      drone_id: payload.droneId,
      delivery_mode: payload.deliveryMode,
      eta: payload.etaMinutes,
      items_summary: itemsSummary,
      total_weight: `${payload.totalWeightKg.toFixed(2)} kg`,
      weight_surcharge: payload.isHeavySurchargeApplied
        ? `+₹${payload.weightSurcharge.toFixed(2)} (+20% Heavy-Item Aerial Stabilization Surcharge)`
        : '₹0.00 (Standard rate)',
      subtotal: `₹${payload.subtotal.toFixed(2)}`,
      delivery_fee: `₹${payload.deliveryFee.toFixed(2)}`,
      total_amount: `₹${payload.total.toFixed(2)}`,
      timestamp: new Date().toLocaleString(),
    };

    console.log('📧 [QuickMart] Dispatching EmailJS receipt to:', payload.recipientEmail);

    const response = await emailjs.send(
      EMAILJS_CONFIG.SERVICE_ID,
      EMAILJS_CONFIG.TEMPLATE_ID,
      templateParams,
      {
        publicKey: EMAILJS_CONFIG.PUBLIC_KEY,
      }
    );

    console.log('✅ [QuickMart] EmailJS receipt successfully sent!', response.status, response.text);
    return {
      success: true,
      message: `Receipt successfully delivered to ${payload.recipientEmail}`,
    };
  } catch (error: any) {
    console.error('❌ [QuickMart] Failed to send EmailJS receipt:', error);
    return {
      success: false,
      message: 'Failed to dispatch email receipt. Please verify EmailJS API credentials.',
      error,
    };
  }
}
