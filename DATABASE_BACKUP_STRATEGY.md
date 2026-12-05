# HouseHunt Database Backup Strategy

## Overview
This document outlines the comprehensive backup strategy for the HouseHunt MySQL database to ensure data durability, disaster recovery, and business continuity.

## Backup Types

### 1. Full Daily Backup
- **Schedule:** Every day at 2:00 AM UTC
- **Retention:** 30 days
- **Method:** mysqldump with compression
- **Storage:** S3 bucket with versioning enabled

### 2. Incremental Hourly Backup
- **Schedule:** Every hour
- **Retention:** 7 days
- **Method:** MySQL binary log backup
- **Storage:** S3 bucket

### 3. Transaction Log Backup
- **Schedule:** Every 15 minutes
- **Retention:** 48 hours
- **Method:** Binary log shipping
- **Storage:** S3 bucket

## Backup Implementation

### Full Backup Script
```bash
#!/bin/bash
# /opt/househunt/backup/full_backup.sh

DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/opt/househunt/backups/full"
S3_BUCKET="s3://househunt-database-backups"
DB_NAME="househunta"
DB_USER="${DB_USERNAME}"
DB_PASS="${DB_PASSWORD}"
DB_HOST="localhost"

# Create backup directory
mkdir -p ${BACKUP_DIR}

# Perform full backup
mysqldump -h ${DB_HOST} -u ${DB_USER} -p${DB_PASS} \
  --single-transaction \
  --routines \
  --triggers \
  --events \
  --hex-blob \
  --complete-insert \
  ${DB_NAME} | gzip > ${BACKUP_DIR}/househunt_full_${DATE}.sql.gz

# Calculate checksum
sha256sum ${BACKUP_DIR}/househunt_full_${DATE}.sql.gz > ${BACKUP_DIR}/househunt_full_${DATE}.sha256

# Upload to S3
aws s3 cp ${BACKUP_DIR}/househunt_full_${DATE}.sql.gz ${S3_BUCKET}/full/
aws s3 cp ${BACKUP_DIR}/househunt_full_${DATE}.sha256 ${S3_BUCKET}/full/

# Verify upload
aws s3 ls ${S3_BUCKET}/full/househunt_full_${DATE}.sql.gz

# Clean up local files older than 7 days
find ${BACKUP_DIR} -name "*.sql.gz" -mtime +7 -delete
find ${BACKUP_DIR} -name "*.sha256" -mtime +7 -delete

# Log success
echo "$(date): Full backup completed successfully - househunt_full_${DATE}.sql.gz" >> /var/log/househunt/backup.log
```

### Incremental Backup Script
```bash
#!/bin/bash
# /opt/househunt/backup/incremental_backup.sh

DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/opt/househunt/backups/incremental"
S3_BUCKET="s3://househunt-database-backups"
MYSQL_DATA_DIR="/var/lib/mysql"

# Create backup directory
mkdir -p ${BACKUP_DIR}

# Flush logs to start new binary log
mysql -u root -p"${DB_PASSWORD}" -e "FLUSH LOGS;"

# Get current binary log position
CURRENT_LOG=$(mysql -u root -p"${DB_PASSWORD}" -e "SHOW MASTER STATUS\G" | grep File | awk '{print $2}')

# Copy binary logs
cp ${MYSQL_DATA_DIR}/mysql-bin.* ${BACKUP_DIR}/

# Compress binary logs
gzip ${BACKUP_DIR}/mysql-bin.*

# Upload to S3
aws s3 sync ${BACKUP_DIR}/ ${S3_BUCKET}/incremental/ --exclude "*" --include "mysql-bin.*.gz"

# Clean up local files
find ${BACKUP_DIR} -name "mysql-bin.*.gz" -mtime +1 -delete

echo "$(date): Incremental backup completed" >> /var/log/househunt/backup.log
```

## Disaster Recovery Procedures

### Recovery Time Objective (RTO)
- **Full Recovery:** 2 hours
- **Point-in-Time Recovery:** 30 minutes
- **Critical Data Recovery:** 15 minutes

### Recovery Point Objective (RPO)
- **Maximum Data Loss:** 15 minutes (transaction logs)
- **Typical Data Loss:** 0-5 minutes

### Recovery Steps

#### 1. Full Database Recovery
```bash
# Stop application
systemctl stop househunt

# Download latest full backup
aws s3 cp s3://househunt-database-backups/full/househunt_full_LATEST.sql.gz /tmp/

# Verify checksum
sha256sum -c /tmp/househunt_full_LATEST.sha256

# Drop existing database
mysql -u root -p -e "DROP DATABASE IF EXISTS househunta;"

# Create new database
mysql -u root -p -e "CREATE DATABASE househunta CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# Restore from backup
gunzip -c /tmp/househunt_full_LATEST.sql.gz | mysql -u root -p househunta

# Apply incremental backups (if needed)
# ... (apply binary logs in sequence)

# Verify data integrity
mysql -u root -p househunta -e "SELECT COUNT(*) FROM users;"

# Start application
systemctl start househunt
```

#### 2. Point-in-Time Recovery
```bash
# Identify target recovery time
TARGET_TIME="2026-03-27 14:30:00"

# Find full backup before target time
# ... (locate appropriate full backup)

# Restore full backup
# ... (as above)

# Apply binary logs up to target time
mysqlbinlog --stop-datetime="${TARGET_TIME}" /path/to/binlog.* | mysql -u root -p

# Verify recovery
mysql -u root -p househunta -e "SELECT * FROM audit_logs WHERE timestamp < '${TARGET_TIME}' ORDER BY id DESC LIMIT 10;"
```

## Monitoring and Alerting

### Backup Monitoring
```yaml
# CloudWatch Alarms
BackupFailureAlarm:
  Type: AWS::CloudWatch::Alarm
  Properties:
    AlarmName: HouseHunt-Backup-Failure
    AlarmDescription: Alert when backup fails
    MetricName: BackupFailureCount
    Namespace: HouseHunt/Backup
    Statistic: Sum
    Period: 86400
    EvaluationPeriods: 1
    Threshold: 1
    ComparisonOperator: GreaterThanOrEqualToThreshold
    AlarmActions:
      - !Ref BackupFailureSNSTopic

StorageUsageAlarm:
  Type: AWS::CloudWatch::Alarm
  Properties:
    AlarmName: HouseHunt-Backup-Storage-High
    AlarmDescription: Alert when backup storage usage exceeds threshold
    MetricName: BackupStorageUsage
    Namespace: HouseHunt/Backup
    Statistic: Maximum
    Period: 3600
    EvaluationPeriods: 1
    Threshold: 80
    ComparisonOperator: GreaterThanOrEqualToThreshold
```

### Health Checks
```bash
#!/bin/bash
# /opt/househunt/backup/health_check.sh

# Check backup age
LATEST_BACKUP=$(aws s3 ls s3://househunt-database-backups/full/ | sort | tail -n 1 | awk '{print $4}')
BACKUP_AGE=$(( ($(date +%s) - $(date -d "${LATEST_BACKUP:18:8}" +%s)) / 86400 ))

if [ ${BACKUP_AGE} -gt 2 ]; then
    echo "ALERT: Latest backup is ${BACKUP_AGE} days old"
    # Send alert
fi

# Check backup integrity
aws s3 cp s3://househunt-database-backups/full/${LATEST_BACKUP} /tmp/test_backup.sql.gz
gunzip -t /tmp/test_backup.sql.gz
if [ $? -ne 0 ]; then
    echo "ALERT: Backup integrity check failed"
    # Send alert
fi

# Check S3 bucket size
BUCKET_SIZE=$(aws s3 ls s3://househunt-database-backups --recursive --summarize | grep "Total Size" | awk '{print $3}')
if [ ${BUCKET_SIZE} -gt 107374182400 ]; then  # 100GB
    echo "ALERT: Backup storage exceeds 100GB"
    # Send alert
fi
```

## Security Considerations

### Encryption
- **At Rest:** AES-256 encryption for all backups in S3
- **In Transit:** TLS 1.3 for all data transfer
- **Access Control:** IAM roles with least privilege principle

### Access Control
```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "s3:PutObject",
        "s3:GetObject",
        "s3:ListBucket"
      ],
      "Resource": [
        "arn:aws:s3:::househunt-database-backups",
        "arn:aws:s3:::househunt-database-backups/*"
      ],
      "Condition": {
        "IpAddress": {
          "aws:SourceIp": "YOUR_SERVER_IP/32"
        }
      }
    }
  ]
}
```

## Testing Schedule

### Monthly Recovery Test
- Restore from latest full backup to test environment
- Verify data integrity and application functionality
- Document recovery time and any issues

### Quarterly Disaster Recovery Drill
- Simulate complete database failure
- Execute full recovery procedure
- Measure actual RTO and RPO
- Update procedures based on findings

## Cost Optimization

### Storage Classes
- **Frequent Access:** Last 30 days (Standard)
- **Infrequent Access:** 30-90 days (Standard-IA)
- **Archive:** 90+ days (Glacier)

### Lifecycle Policies
```json
{
  "Rules": [
    {
      "ID": "BackupLifecycle",
      "Status": "Enabled",
      "Transitions": [
        {
          "Days": 30,
          "StorageClass": "STANDARD_IA"
        },
        {
          "Days": 90,
          "StorageClass": "GLACIER"
        }
      ],
      "Expiration": {
        "Days": 365
      }
    }
  ]
}
```

## Compliance

### GDPR Compliance
- Backups contain user data and must comply with GDPR
- Data retention aligned with user deletion requests
- Backup encryption meets GDPR security requirements

### Audit Trail
- All backup operations logged
- Recovery operations documented
- Access to backups audited

## Emergency Contacts

- **Database Administrator:** dba@househunt.com
- **DevOps Team:** devops@househunt.com
- **AWS Support:** [Support Case]
- **On-Call Engineer:** +1-XXX-XXX-XXXX

---

**Last Updated:** 2026-03-27
**Version:** 1.0
**Owner:** DevOps Team