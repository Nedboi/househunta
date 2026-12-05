import React from 'react';
import { View, Text, StyleSheet } from 'react-native';

const icons: Record<string, string> = {
  Browse: 'Search',
  Swipes: 'heart',
  Chats: 'chat',
  Matches: 'flame',
  Report: 'flag',
  Profile: 'person',
  Dashboard: 'grid',
  Properties: 'home',
};

interface TabBarIconProps {
  route: string;
  focused: boolean;
  color: string;
  size: number;
  isLandlord?: boolean;
}

export const TabBarIcon = ({ route, focused, color, size }: TabBarIconProps) => {
  const iconName = icons[route] || 'ellipse';
  return (
    <Text style={{ fontSize: size, color: focused ? '#6366f1' : color }}>
      {iconName}
    </Text>
  );
};

export { icons };
