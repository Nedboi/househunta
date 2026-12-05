import React, { useState } from 'react';
import { View, Text, TouchableOpacity, StyleSheet, Alert } from 'react-native';
import { SettingsAPI } from '../api/client';
import { useAuth } from '../contexts/AuthContext';

const SelectRoleScreen = ({ navigation }: any) => {
  const { refreshUser } = useAuth();
  const [selectedRole, setSelectedRole] = useState<'TENANT' | 'LANDLORD'>('TENANT');
  const [saving, setSaving] = useState(false);

  const handleSave = async () => {
    setSaving(true);
    try {
      await SettingsAPI.updateProfile({ role: selectedRole });
      await refreshUser();
      Alert.alert('Success', 'Your role has been set. Let\'s get started!', [
        { text: 'OK', onPress: () => navigation.replace('Main') }
      ]);
    } catch (err) {
      Alert.alert('Error', 'Failed to save role');
    } finally {
      setSaving(false);
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <View style={styles.logo}>
          <Text style={styles.logoTxt}>🏠</Text>
        </View>
        <Text style={styles.title}>Choose Your Role</Text>
        <Text style={styles.subtitle}>How will you use HouseHunta?</Text>
      </View>

      <View style={styles.options}>
        <TouchableOpacity
          style={[styles.option, selectedRole === 'TENANT' && styles.optionActive]}
          onPress={() => setSelectedRole('TENANT')}
        >
          <Text style={styles.optionIcon}>🏠</Text>
          <Text style={styles.optionTitle}>Tenant</Text>
          <Text style={styles.optionDesc}>I'm looking for a property to rent</Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.option, selectedRole === 'LANDLORD' && styles.optionActive]}
          onPress={() => setSelectedRole('LANDLORD')}
        >
          <Text style={styles.optionIcon}>🏢</Text>
          <Text style={styles.optionTitle}>Landlord</Text>
          <Text style={styles.optionDesc}>I have properties to list</Text>
        </TouchableOpacity>
      </View>

      <View style={styles.footer}>
        <TouchableOpacity
          style={[styles.saveBtn, saving && styles.saveBtnDisabled]}
          onPress={handleSave}
          disabled={saving}
        >
          <Text style={styles.saveBtnText}>{saving ? 'Saving...' : 'Continue'}</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0f172a' },
  header: { alignItems: 'center', paddingTop: 80, paddingBottom: 30 },
  logo: {
    width: 64, height: 64, borderRadius: 16, backgroundColor: '#6366f1',
    alignItems: 'center', justifyContent: 'center', marginBottom: 12,
  },
  logoTxt: { fontSize: 32 },
  title: { fontSize: 24, fontWeight: '800', color: '#ffffff', marginBottom: 4 },
  subtitle: { fontSize: 15, color: '#94a3b8' },
  options: { padding: 24, gap: 16 },
  option: {
    backgroundColor: '#1e293b',
    borderRadius: 16,
    padding: 20,
    borderWidth: 2,
    borderColor: '#334155',
    alignItems: 'center',
    gap: 8,
  },
  optionActive: { borderColor: '#6366f1', backgroundColor: 'rgba(99, 102, 241, .1)' },
  optionIcon: { fontSize: 32 },
  optionTitle: { fontSize: 18, fontWeight: '700', color: '#ffffff' },
  optionDesc: { fontSize: 13, color: '#94a3b8', textAlign: 'center' },
  footer: { marginTop: 'auto', padding: 24, paddingBottom: 40 },
  saveBtn: {
    backgroundColor: '#6366f1',
    borderRadius: 12,
    padding: 16,
    alignItems: 'center',
    shadowColor: '#6366f1',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.4,
    shadowRadius: 12,
    elevation: 4,
  },
  saveBtnDisabled: { opacity: 0.6 },
  saveBtnText: { color: '#ffffff', fontSize: 16, fontWeight: '700' },
});

export default SelectRoleScreen;
