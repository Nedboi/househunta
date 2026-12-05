import React, { useEffect, useState } from 'react';
import { View, Text, StyleSheet, FlatList, TouchableOpacity, ActivityIndicator } from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { PropertyAPI } from '../api/client';
import { Property } from '../types';

const PropertiesScreen = ({ navigation }: any) => {
  const [properties, setProperties] = useState<Property[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadProperties();
  }, []);

  const loadProperties = async () => {
    setLoading(true);
    try {
      const userId = await AsyncStorage.getItem('userId');
      const res = await PropertyAPI.getAll(0, 50);
      const data = Array.isArray(res) ? res : (res.data || []);
      const filtered = data.filter((p: Property) => p.landlord?.user?.id == userId || p.landlord?.id == userId);
      setProperties(filtered.length ? filtered : data);
    } catch (err) {
      console.error('Failed to load properties:', err);
    } finally {
      setLoading(false);
    }
  };

  const formatPrice = (price: number) => {
    return new Intl.NumberFormat('en-NG', {
      style: 'currency', currency: 'NGN', minimumFractionDigits: 0, maximumFractionDigits: 0
    }).format(price);
  };

  if (loading) {
    return (
      <View style={styles.container}>
        <ActivityIndicator size="large" color="#6366f1" style={{ marginTop: 100 }} />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>My Properties</Text>
        <TouchableOpacity
          style={styles.addBtn}
          onPress={() => navigation.navigate('AddProperty')}
        >
          <Text style={styles.addBtnText}>+</Text>
        </TouchableOpacity>
      </View>

      {properties.length === 0 ? (
        <View style={styles.emptyState}>
          <Text style={{ fontSize: 48, marginBottom: 16 }}>🏢</Text>
          <Text style={styles.emptyTitle}>No properties yet</Text>
          <Text style={styles.emptyText}>Add your first property to start getting matches.</Text>
        </View>
      ) : (
        <FlatList
          data={properties}
          keyExtractor={(item) => item.id.toString()}
          renderItem={({ item }) => (
            <TouchableOpacity style={styles.propertyCard} onPress={() => {}}>
              <View style={styles.propertyImage}>
                <Text style={styles.propertyImgPlaceholder}>🏠</Text>
              </View>
              <View style={styles.propertyContent}>
                <Text style={styles.propertyTitle}>{item.title}</Text>
                <Text style={styles.propertyLocation}>{item.location?.name || 'Lagos'}</Text>
                <View style={styles.propertyPriceRow}>
                  <Text style={styles.propertyPrice}>{formatPrice(item.price)}</Text>
                  <Text style={styles.propertyBadge}>● {item.bedrooms || 0}b/{item.bathrooms || 0}ba</Text>
                </View>
              </View>
            </TouchableOpacity>
          )}
        />
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0f172a', paddingTop: 56 },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#334155',
  },
  headerTitle: { fontSize: 20, fontWeight: '700', color: '#ffffff' },
  addBtn: {
    width: 36, height: 36, borderRadius: 18, backgroundColor: '#6366f1',
    alignItems: 'center', justifyContent: 'center',
  },
  addBtnText: { color: '#ffffff', fontSize: 20, fontWeight: '700' },
  propertyCard: {
    flexDirection: 'row',
    gap: 12,
    padding: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#334155',
  },
  propertyImage: {
    width: 80, height: 80, borderRadius: 8, backgroundColor: '#374151',
    alignItems: 'center', justifyContent: 'center',
  },
  propertyImgPlaceholder: { fontSize: 28 },
  propertyContent: { flex: 1 },
  propertyTitle: { fontSize: 15, fontWeight: '700', color: '#ffffff', marginBottom: 2 },
  propertyLocation: { fontSize: 12, color: '#94a3b8', marginBottom: 6 },
  propertyPriceRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  propertyPrice: { fontSize: 16, fontWeight: '800', color: '#6366f1' },
  propertyBadge: { fontSize: 11, color: '#94a3b8', backgroundColor: '#1e293b', paddingHorizontal: 8, paddingVertical: 4, borderRadius: 12 },
  emptyState: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  emptyTitle: { fontSize: 18, fontWeight: '700', color: '#ffffff', marginBottom: 8 },
  emptyText: { fontSize: 14, color: '#64748b', textAlign: 'center', paddingHorizontal: 40 },
});

export default PropertiesScreen;
