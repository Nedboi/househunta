import React, { useEffect, useState } from 'react';
import { View, Text, StyleSheet, FlatList, ActivityIndicator } from 'react-native';
import { SwipeAPI } from '../api/client';
import { SwipeMatch } from '../types';

const MatchesScreen = () => {
  const [matches, setMatches] = useState<SwipeMatch[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadMatches();
  }, []);

  const loadMatches = async () => {
    setLoading(true);
    try {
      const res = await SwipeAPI.getMatches();
      const data = Array.isArray(res) ? res : (res.data || []);
      setMatches(data);
    } catch (err) {
      console.error('Failed to load matches:', err);
    } finally {
      setLoading(false);
    }
  };

  const formatTime = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diff = now.getTime() - date.getTime();
    const minutes = Math.floor(diff / 60000);
    if (minutes < 60) return `${minutes}m ago`;
    const hours = Math.floor(diff / 3600000);
    if (hours < 24) return `${hours}h ago`;
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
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
        <Text style={styles.headerTitle}>Potential Tenants</Text>
        <Text style={styles.headerSubtitle}>{matches.length} match{matches.length !== 1 ? 'es' : ''}</Text>
      </View>

      {matches.length === 0 ? (
        <View style={styles.emptyState}>
          <Text style={{ fontSize: 48, marginBottom: 16 }}>❤️</Text>
          <Text style={styles.emptyTitle}>No matches yet</Text>
          <Text style={styles.emptyText}>When tenants swipe right on your properties, they'll appear here.</Text>
        </View>
      ) : (
        <FlatList
          data={matches}
          keyExtractor={(item) => item.id?.toString() || Math.random().toString()}
          renderItem={({ item }) => (
            <View style={styles.matchCard}>
              <View style={styles.avatar}>
                <Text style={styles.avatarText}>{item.tenantName?.charAt(0) || '?'}</Text>
              </View>
              <View style={styles.matchInfo}>
                <Text style={styles.matchName}>{item.tenantName || 'Tenant'}</Text>
                <Text style={styles.matchProperty}>{item.propertyTitle || 'Property'}</Text>
                <Text style={styles.matchDate}>Matched {formatTime(item.matchDate)}</Text>
              </View>
            </View>
          )}
        />
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0f172a', paddingTop: 56 },
  header: { padding: 16, borderBottomWidth: 1, borderBottomColor: '#334155' },
  headerTitle: { fontSize: 20, fontWeight: '700', color: '#ffffff' },
  headerSubtitle: { fontSize: 13, color: '#94a3b8', marginTop: 2 },
  emptyState: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  emptyTitle: { fontSize: 18, fontWeight: '700', color: '#ffffff', marginBottom: 8 },
  emptyText: { fontSize: 14, color: '#64748b', textAlign: 'center', paddingHorizontal: 40 },
  matchCard: { flexDirection: 'row', alignItems: 'center', gap: 12, padding: 16, borderBottomWidth: 1, borderBottomColor: '#334155' },
  avatar: { width: 56, height: 56, borderRadius: 28, backgroundColor: '#6366f1', alignItems: 'center', justifyContent: 'center' },
  avatarText: { color: '#ffffff', fontSize: 20, fontWeight: '700' },
  matchInfo: { flex: 1 },
  matchName: { fontSize: 15, fontWeight: '700', color: '#ffffff', marginBottom: 2 },
  matchProperty: { fontSize: 13, color: '#6366f1' },
  matchDate: { fontSize: 11, color: '#64748b', marginTop: 2 },
});

export default MatchesScreen;
