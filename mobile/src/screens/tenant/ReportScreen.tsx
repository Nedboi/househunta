import React, { useEffect, useState } from 'react';
import { View, Text, StyleSheet, ScrollView, TouchableOpacity, TextInput, Alert, ActivityIndicator } from 'react-native';
import { ReportAPI } from '../api/client';

const REPORT_REASONS = [
  { id: 'HIKING_FEES', label: 'Hiking agency fees / excessive charges' },
  { id: 'SCAM', label: 'Fake listing / scam' },
  { id: 'HARASSMENT', label: 'Harassment or unprofessional conduct' },
  { id: 'FALSE_AD', label: 'False advertising' },
  { id: 'NO_REFUND', label: 'Refusing to refund deposit' },
  { id: 'OTHER', label: 'Other' },
];

interface ReportScreenProps {
  route?: { params?: { reportedUserId?: number; reportedUserType?: string; reportType?: 'user' | 'property' } };
  navigation?: any;
}

const ReportScreen = ({ route, navigation }: ReportScreenProps) => {
  const [reports, setReports] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [selectedReason, setSelectedReason] = useState<string>('');
  const [details, setDetails] = useState('');

  useEffect(() => {
    loadReports();
  }, []);

  const loadReports = async () => {
    setLoading(true);
    try {
      const res = await ReportAPI.getMyReports();
      const data = Array.isArray(res) ? res : (res?.data || []);
      setReports(data);
    } catch (err) {
      console.error('Failed to load reports:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async () => {
    if (!selectedReason) {
      Alert.alert('Error', 'Please select a reason');
      return;
    }
    if (!details.trim()) {
      Alert.alert('Error', 'Please provide details');
      return;
    }

    setSubmitting(true);
    try {
      if (route?.params?.reportType === 'user' && route?.params?.reportedUserId) {
        await ReportAPI.reportUser(route.params.reportedUserId, {
          reason: selectedReason,
          details,
        });
      }
      Alert.alert('Success', 'Report submitted successfully. We will review it and take appropriate action.', [
        { text: 'OK', onPress: () => {
          setSelectedReason('');
          setDetails('');
          loadReports();
          navigation?.goBack();
        }}
      ]);
    } catch (err: any) {
      Alert.alert('Error', err.message || 'Failed to submit report');
    } finally {
      setSubmitting(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'RESOLVED': return '#10b981';
      case 'DISMISSED': return '#ef4444';
      case 'REVIEWING': return '#f59e0b';
      default: return '#6366f1';
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Report Issue</Text>
        <Text style={styles.headerSubtitle}>Report landlords, agents, or properties for violations</Text>
      </View>

      <ScrollView showsVerticalScrollIndicator={false}>
        <View style={styles.formSection}>
          <Text style={styles.formLabel}>Reason</Text>
          {REPORT_REASONS.map(reason => (
            <TouchableOpacity
              key={reason.id}
              style={[
                styles.reasonOption,
                selectedReason === reason.id && styles.reasonOptionActive,
              ]}
              onPress={() => setSelectedReason(reason.id)}
            >
              <Text style={[styles.reasonText, selectedReason === reason.id && styles.reasonTextActive]}>
                {reason.label}
              </Text>
            </TouchableOpacity>
          ))}

          <Text style={styles.formLabel}>Details</Text>
          <TextInput
            style={styles.detailsInput}
            placeholder="Describe the issue in detail..."
            placeholderTextColor="#64748b"
            value={details}
            onChangeText={setDetails}
            multiline
            numberOfLines={4}
            textAlignVertical="top"
          />

          <TouchableOpacity
            style={[styles.submitBtn, (!selectedReason || !details.trim() || submitting) && styles.submitBtnDisabled]}
            onPress={handleSubmit}
            disabled={!selectedReason || !details.trim() || submitting}
          >
            {submitting ? (
              <ActivityIndicator color="#ffffff" />
            ) : (
              <Text style={styles.submitBtnText}>Submit Report</Text>
            )}
          </TouchableOpacity>
        </View>

        <View style={styles.reportsSection}>
          <Text style={styles.reportsTitle}>Your Reports</Text>
          {loading ? (
            <ActivityIndicator color="#6366f1" style={{ marginTop: 20 }} />
          ) : reports.length === 0 ? (
            <View style={styles.emptyState}>
              <Text style={{ fontSize: 32, marginBottom: 12 }}>📝</Text>
              <Text style={styles.emptyText}>No reports submitted yet</Text>
            </View>
          ) : (
            reports.map(report => (
              <View key={report.id} style={styles.reportItem}>
                <View style={styles.reportHeader}>
                  <Text style={styles.reportReason}>{report.reason}</Text>
                  <View style={[styles.statusBadge, { backgroundColor: getStatusColor(report.status) + '20' }]}>
                    <Text style={[styles.statusText, { color: getStatusColor(report.status) }]}>
                      {report.status}
                    </Text>
                  </View>
                </View>
                {report.details && (
                  <Text style={styles.reportDetails} numberOfLines={3}>
                    {report.details}
                  </Text>
                )}
                <Text style={styles.reportDate}>{formatDate(report.createdAt)}</Text>
              </View>
            ))
          )}
        </View>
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
  header: {
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#334155',
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: '700',
    color: '#ffffff',
  },
  headerSubtitle: {
    fontSize: 13,
    color: '#94a3b8',
    marginTop: 2,
  },
  formSection: {
    padding: 16,
  },
  formLabel: {
    fontSize: 13,
    fontWeight: '600',
    color: '#94a3b8',
    marginBottom: 8,
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  reasonOption: {
    backgroundColor: '#1e293b',
    borderRadius: 12,
    padding: 14,
    marginBottom: 8,
    borderWidth: 1,
    borderColor: '#334155',
  },
  reasonOptionActive: {
    borderColor: '#6366f1',
    backgroundColor: 'rgba(99, 102, 241, .1)',
  },
  reasonText: {
    fontSize: 14,
    color: '#94a3b8',
  },
  reasonTextActive: {
    color: '#ffffff',
    fontWeight: '600',
  },
  detailsInput: {
    backgroundColor: '#1e293b',
    borderRadius: 12,
    padding: 14,
    color: '#ffffff',
    fontSize: 14,
    borderWidth: 1,
    borderColor: '#334155',
    minHeight: 100,
    textAlignVertical: 'top',
  },
  submitBtn: {
    backgroundColor: '#6366f1',
    borderRadius: 12,
    padding: 16,
    alignItems: 'center',
    marginTop: 16,
    shadowColor: '#6366f1',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.4,
    shadowRadius: 12,
    elevation: 4,
  },
  submitBtnDisabled: {
    opacity: 0.6,
  },
  submitBtnText: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: '700',
  },
  reportsSection: {
    padding: 16,
    borderTopWidth: 1,
    borderTopColor: '#334155',
  },
  reportsTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
    marginBottom: 12,
  },
  reportItem: {
    backgroundColor: '#1e293b',
    borderRadius: 12,
    padding: 14,
    marginBottom: 10,
    borderWidth: 1,
    borderColor: '#334155',
  },
  reportHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 6,
  },
  reportReason: {
    fontSize: 14,
    fontWeight: '700',
    color: '#ffffff',
    flex: 1,
  },
  statusBadge: {
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 12,
  },
  statusText: {
    fontSize: 11,
    fontWeight: '700',
    textTransform: 'uppercase',
  },
  reportDetails: {
    fontSize: 13,
    color: '#94a3b8',
    marginBottom: 6,
  },
  reportDate: {
    fontSize: 11,
    color: '#64748b',
    textAlign: 'right',
  },
  emptyState: {
    alignItems: 'center',
    padding: 30,
  },
  emptyText: {
    color: '#64748b',
    fontSize: 13,
  },
});

export default ReportScreen;
