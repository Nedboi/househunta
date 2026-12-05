import React, { useEffect, useState, useRef } from 'react';
import { View, Text, StyleSheet, Image, Dimensions, TouchableOpacity, Animated } from 'react-native';
import { SwipeAPI } from '../api/client';
import { Property } from '../types';

import AsyncStorage from '@react-native-async-storage/async-storage';

const { width: SCREEN_WIDTH } = Dimensions.get('window');

const SwipeScreen = () => {
  const [queue, setQueue] = useState<Property[]>([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [loading, setLoading] = useState(true);
  const position = useRef(new Animated.ValueXY()).current;

  useEffect(() => {
    loadQueue();
  }, []);

  const loadQueue = async () => {
    setLoading(true);
    try {
      const res = await SwipeAPI.getQueue(1, 20);
      const data = Array.isArray(res) ? res : (res.data || []);
      setQueue(data);
    } catch (err) {
      console.error('Failed to load queue:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSwipe = async (direction: 'RIGHT' | 'LEFT') => {
    const property = queue[currentIndex];
    const userId = await AsyncStorage.getItem('userId');
    const tenantId = parseInt(userId || '0', 10);
    if (!property || !tenantId) return;

    position.extractOffset();
    try {
      await SwipeAPI.swipe(tenantId, property.id, direction);
      Animated.timing(position, {
        toValue: { x: direction === 'RIGHT' ? SCREEN_WIDTH * 1.5 : -SCREEN_WIDTH * 1.5, y: 0 },
        duration: 300,
        useNativeDriver: true,
      }).start(() => {
        position.setValue({ x: 0, y: 0 });
        setCurrentIndex(c => c + 1);
      });
    } catch (err) {
      console.error('Swipe failed:', err);
    }
  };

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
        <Text style={{ color: '#94a3b8', textAlign: 'center', marginTop: 100 }}>Loading properties...</Text>
      </View>
    );
  }

  if (currentIndex >= queue.length) {
    return (
      <View style={styles.container}>
        <View style={styles.emptyState}>
          <Text style={{ fontSize: 48, marginBottom: 16 }}>🎉</Text>
          <Text style={styles.emptyTitle}>All caught up!</Text>
          <Text style={styles.emptyText}>No more properties to review right now.</Text>
        </View>
      </View>
    );
  }

  const property = queue[currentIndex];

  return (
    <View style={styles.container}>
      <View style={styles.cardContainer}>
        <Animated.View
          style={[
            styles.card,
            {
              transform: position.getTranslateTransform(),
            },
          ]}
        >
          <Image
            source={{ uri: property.imageUrl || 'https://via.placeholder.com/400x400?text=Property' }}
            style={styles.cardImage}
          />
          <View style={styles.cardBadges}>
            <View style={[styles.badge, styles.badgeFeatured]}>
              <Text style={styles.badgeText}>{formatPrice(property.price)}</Text>
            </View>
            {property.bedrooms !== undefined && (
              <View style={[styles.badge, styles.badgeStat]}>
                <Text style={styles.badgeText}>● {property.bedrooms} bed</Text>
              </View>
            )}
            {property.bathrooms !== undefined && (
              <View style={[styles.badge, styles.badgeStat]}>
                <Text style={styles.badgeText}>● {property.bathrooms} bath</Text>
              </View>
            )}
          </View>
          <View style={styles.cardInfo}>
            <Text style={styles.cardTitle}>{property.title}</Text>
            <Text style={styles.cardLocation}>{property.location?.name || 'Lagos'}</Text>
          </View>
        </Animated.View>
      </View>

      <View style={styles.actions}>
        <TouchableOpacity style={[styles.actionBtn, styles.btnPass]} onPress={() => handleSwipe('LEFT')}>
          <Text style={styles.actionIcon}>✕</Text>
        </TouchableOpacity>
        <TouchableOpacity style={[styles.actionBtn, styles.btnLike]} onPress={() => handleSwipe('RIGHT')}>
          <Text style={styles.actionIcon}>♥</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#0f172a',
    paddingTop: 56,
  },
  cardContainer: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    padding: 20,
  },
  card: {
    width: SCREEN_WIDTH - 40,
    borderRadius: 20,
    backgroundColor: '#1e293b',
    overflow: 'hidden',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 10 },
    shadowOpacity: 0.3,
    shadowRadius: 20,
    elevation: 8,
    borderWidth: 1,
    borderColor: '#334155',
  },
  cardImage: {
    width: '100%',
    height: 280,
    resizeMode: 'cover',
  },
  cardBadges: {
    position: 'absolute',
    top: 12,
    left: 12,
    gap: 6,
  },
  badge: {
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 12,
  },
  badgeFeatured: {
    backgroundColor: 'rgba(0,0,0,0.7)',
    alignSelf: 'flex-start',
  },
  badgeStat: {
    backgroundColor: 'rgba(0,0,0,0.7)',
  },
  badgeText: {
    color: '#ffffff',
    fontSize: 11,
    fontWeight: '700',
  },
  cardInfo: {
    padding: 16,
  },
  cardTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: '#ffffff',
    marginBottom: 4,
  },
  cardLocation: {
    fontSize: 13,
    color: '#94a3b8',
  },
  actions: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: 20,
    paddingBottom: 80,
    marginBottom: 20,
  },
  actionBtn: {
    width: 64,
    height: 64,
    borderRadius: 32,
    alignItems: 'center',
    justifyContent: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 4,
  },
  btnPass: {
    backgroundColor: '#374151',
  },
  btnLike: {
    backgroundColor: '#10b981',
  },
  actionIcon: {
    fontSize: 24,
    color: '#ffffff',
    fontWeight: '700',
  },
  emptyState: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  emptyTitle: {
    fontSize: 20,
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

export default SwipeScreen;
