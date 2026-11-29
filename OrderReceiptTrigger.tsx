import React, { useState } from 'react';
import { View, Text, TouchableOpacity, ActivityIndicator, StyleSheet, Alert } from 'react-native';
import { sendOrderReceiptEmail, OrderReceiptPayload } from './QuickMartEmailService';

interface Props {
  order: OrderReceiptPayload;
  onContinueToTracking: () => void;
}

export const OrderReceiptTrigger: React.FC<Props> = ({ order, onContinueToTracking }) => {
  const [sending, setSending] = useState(false);
  const [sentSuccess, setSentSuccess] = useState(false);

  const handleResendReceipt = async () => {
    setSending(true);
    const result = await sendOrderReceiptEmail(order);
    setSending(false);

    if (result.success) {
      setSentSuccess(true);
      Alert.alert('Receipt Sent', `A detailed invoice has been emailed to ${order.recipientEmail}`);
    } else {
      Alert.alert('Email Delivery Notice', result.message);
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.badgeRow}>
        <View style={styles.dot} />
        <Text style={styles.badgeText}>EMAILJS RECEIPT ACTIVE</Text>
      </View>

      <Text style={styles.heading}>Order Receipt Dispatched</Text>
      <Text style={styles.subtext}>
        A formatted receipt including Drone ID ({order.droneId}), flight ETA ({order.etaMinutes}), and dynamic weight breakdown ({order.totalWeightKg.toFixed(2)} kg) was generated for:
      </Text>
      <Text style={styles.emailText}>{order.recipientEmail}</Text>

      {order.isHeavySurchargeApplied && (
        <View style={styles.surchargeWarning}>
          <Text style={styles.warningText}>
            ⚖️ +20% Heavy-Lift Surcharge applied (+₹${order.weightSurcharge.toFixed(2)}) for payload exceeding 2.0kg.
          </Text>
        </View>
      )}

      <TouchableOpacity
        style={styles.primaryButton}
        onPress={onContinueToTracking}
        activeOpacity={0.8}
      >
        <Text style={styles.primaryButtonText}>Track Drone {order.droneId} Live (60fps)</Text>
      </TouchableOpacity>

      <TouchableOpacity
        style={styles.secondaryButton}
        onPress={handleResendReceipt}
        disabled={sending}
        activeOpacity={0.7}
      >
        {sending ? (
          <ActivityIndicator color="#0336ad" />
        ) : (
          <Text style={styles.secondaryButtonText}>
            {sentSuccess ? '✓ Receipt Re-Sent' : 'Resend Receipt via EmailJS'}
          </Text>
        )}
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    padding: 20,
    marginVertical: 12,
    borderWidth: 1,
    borderColor: '#ECECE8',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.05,
    shadowRadius: 10,
    elevation: 3,
  },
  badgeRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 8,
  },
  dot: {
    width: 8,
    height: 8,
    borderRadius: 4,
    backgroundColor: '#10B981',
    marginRight: 6,
  },
  badgeText: {
    color: '#059669',
    fontSize: 10,
    fontWeight: '800',
    letterSpacing: 0.5,
  },
  heading: {
    fontSize: 20,
    fontWeight: '800',
    color: '#111827',
    marginBottom: 6,
  },
  subtext: {
    fontSize: 13,
    color: '#6B7280',
    lineHeight: 18,
  },
  emailText: {
    fontSize: 14,
    fontWeight: '700',
    color: '#0336ad',
    marginTop: 4,
    marginBottom: 12,
  },
  surchargeWarning: {
    backgroundColor: '#FFF1ED',
    borderWidth: 1,
    borderColor: '#FF3503',
    borderRadius: 10,
    padding: 10,
    marginBottom: 16,
  },
  warningText: {
    color: '#D42800',
    fontSize: 12,
    fontWeight: '600',
  },
  primaryButton: {
    backgroundColor: '#FF3503',
    borderRadius: 14,
    paddingVertical: 14,
    alignItems: 'center',
    marginBottom: 10,
  },
  primaryButtonText: {
    color: '#FFFFFF',
    fontSize: 15,
    fontWeight: '700',
  },
  secondaryButton: {
    backgroundColor: '#EFF6FF',
    borderRadius: 14,
    paddingVertical: 12,
    alignItems: 'center',
  },
  secondaryButtonText: {
    color: '#0336ad',
    fontSize: 14,
    fontWeight: '600',
  },
});
