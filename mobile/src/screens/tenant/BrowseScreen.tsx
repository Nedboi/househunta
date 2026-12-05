import React, { useEffect, useState } from 'react';
import { View, Text, StyleSheet, ScrollView, Image, TouchableOpacity, ActivityIndicator } from 'react-native';
import { PropertyAPI, LocationAPI } from '../api/client';
import { Property, Location as LocationType } from '../types';

const BrowseScreen = () => {
  const [properties, setProperties] = useState<Property[]>([]);
  const [locations, setLocations] = useState<LocationType[]>([]);
  const [loading, setLoading] = useState(true);
  const [selectedLocation, setSelectedLocation] = useState<number | null>(null);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [propsRes, locRes] = await Promise.all([
        PropertyAPI.getAll(0, 20),
        LocationAPI.getAll(),
      ]);
      setProperties(Array.isArray(propsRes) ? propsRes : (propsRes.data || []));
      setLocations(Array.isArray(locRes) ? locRes : (locRes.data || []));
    } catch (err) {
      console.error('Failed to load data:', err);
    } finally {
      setLoading(false);
    }
  };

  const filteredProperties = selectedLocation
    ? properties.filter(p => p.location?.id === selectedLocation)
    : properties;

  const formatPrice = (price: number) => {
    return new Intl.NumberFormat('en-NG', {
      style: 'currency',
      currency: 'NGN',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(price);
  };

  if (loading) {
    return (
      <View style={styles.container}>
        <View style={styles.loadingContainer}>
          <ActivityIndicator size="large" color="#6366f1" />
          <Text style={styles.loadingText}>Finding properties near you...</Text>
        </View>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <View style={styles.locationSelector}>
        <Text style={styles.locationLabel}>📍 Location</Text>
        <ScrollView horizontal showsHorizontalScrollIndicator={false}>
          <TouchableOpacity
            style={[styles.locationChip, !selectedLocation && styles.locationChipActive]}
            onPress={() => setSelectedLocation(null)}
          >
            <Text style={[styles.locationChipText, !selectedLocation && styles.locationChipTextActive]}>All Lagos</Text>
          </TouchableOpacity>
          {locations.map(loc => (
            <TouchableOpacity
              key={loc.id}
              style={[styles.locationChip, selectedLocation === loc.id && styles.locationChipActive]}
              onPress={() => setSelectedLocation(loc.id)}
            >
              <Text style={[styles.locationChipText, selectedLocation === loc.id && styles.locationChipTextActive]}>
                {loc.name}
              </Text>
            </TouchableOpacity>
          ))}
        </ScrollView>
      </View>

      <ScrollView showsVerticalScrollIndicator={false}>
        {filteredProperties.map(property => (
          <TouchableOpacity
            key={property.id}
            style={styles.propertyCard}
            onPress={() => {/* Navigate to detail */}}
          >
            <Image source={{ uri: property.imageUrl || 'https://via.placeholder.com/400x200?text=Property' }} style={styles.propertyImage} />
            <View style={styles.propertyContent}>
              <Text style={styles.propertyTitle}>{property.title}</Text>
              <Text style={styles.propertyLocation}>{property.location?.name || 'Lagos'}, Nigeria</Text>
              <View style={styles.propertyStats}>
                <Text style={styles.propertyPrice}>{formatPrice(property.price)}</Text>
                <View style={styles.statRow}>
                  <Text style={styles.statText}>● {property.bedrooms || 0} bed</Text>
                  <Text style={styles.statText}>● {property.bathrooms || 0} bath</Text>
                </View>
              </View>
            </View>
          </TouchableOpacity>
        ))}

        {filteredProperties.length === 0 && (
          <View style={styles.emptyState}>
            <Text style={styles.emptyIcon}>🏠</Text>
            <Text style={styles.emptyTitle}>No properties found</Text>
            <Text style={styles.emptyText}>Try selecting a different location or check back later.</Text>
          </View>
        )}
      </ScrollView>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#0f172a',
    paddingTop: 56,
  },
  loadingContainer: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  loadingText: {
    marginTop: 16,
    color: '#94a3b8',
    fontSize: 14,
  },
  locationSelector: {
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#334155',
  },
  locationLabel: {
    fontSize: 12,
    fontWeight: '700',
    color: '#818cf8',
    textTransform: 'uppercase',
    marginBottom: 8,
  },
  locationChip: {
    backgroundColor: '#1e293b',
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 20,
    marginRight: 8,
    borderWidth: 1,
    borderColor: '#334155',
  },
  locationChipActive: {
    backgroundColor: '#6366f1',
    borderColor: '#6366f1',
  },
  locationChipText: {
    color: '#94a3b8',
    fontSize: 14,
    fontWeight: '600',
  },
  locationChipTextActive: {
    color: '#ffffff',
  },
  propertyCard: {
    margin: 16,
    marginBottom: 8,
    borderRadius: 12,
    backgroundColor: '#1e293b',
    border: 1,
    borderColor: '#334155',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.1,
    shadowRadius: 12,
    elevation: 4,
    overflow: 'hidden',
  },
  propertyImage: {
    width: '100%',
    height: 160,
    resizeMode: 'cover',
  },
  propertyContent: {
    padding: 12,
  },
  propertyTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
    marginBottom: 4,
  },
  propertyLocation: {
    fontSize: 12,
    color: '#94a3b8',
    marginBottom: 8,
  },
  propertyStats: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  propertyPrice: {
    fontSize: 18,
    fontWeight: '800',
    color: '#6366f1',
  },
  statRow: {
    flexDirection: 'row',
    gap: 8,
  },
  statText: {
    fontSize: 12,
    color: '#94a3b8',
  },
  emptyState: {
    alignItems: 'center',
    padding: 40,
    marginTop: 40,
  },
  emptyIcon: {
    fontSize: 48,
    marginBottom: 12,
  },
  emptyTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: '#ffffff',
    marginBottom: 8,
  },
  emptyText: {
    fontSize: 14,
    color: '#64748b',
    textAlign: 'center',
  },
});

export default BrowseScreen;
