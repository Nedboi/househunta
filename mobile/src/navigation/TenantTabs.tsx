import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { MainTabParamList } from '../types';
import BrowseScreen from '../screens/tenant/BrowseScreen';
import SwipeScreen from '../screens/tenant/SwipeScreen';
import ChatListScreen from '../screens/tenant/ChatListScreen';
import MatchesScreen from '../screens/tenant/MatchesScreen';
import ReportScreen from '../screens/tenant/ReportScreen';
import ProfileScreen from '../screens/tenant/ProfileScreen';
import { TabBarIcon } from '../components/TabBarIcon';

const Tab = createBottomTabNavigator<MainTabParamList>();

const TenantTabs = () => {
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        tabBarIcon: ({ focused, color, size }) => (
          <TabBarIcon route={route.name} focused={focused} color={color} size={size} />
        ),
        tabBarActiveTintColor: '#6366f1',
        tabBarInactiveTintColor: '#64748b',
        tabBarStyle: {
          backgroundColor: '#1e293b',
          borderTopColor: '#334155',
          height: 60,
          paddingBottom: 8,
        },
        tabBarLabelStyle: {
          fontSize: 11,
          fontWeight: '600',
          marginTop: 2,
        },
        headerShown: false,
      })}
    >
      <Tab.Screen name="Browse" component={BrowseScreen} />
      <Tab.Screen name="Swipes" component={SwipeScreen} />
      <Tab.Screen name="Chats" component={ChatListScreen} />
      <Tab.Screen name="Matches" component={MatchesScreen} />
      <Tab.Screen name="Report" component={ReportScreen} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
    </Tab.Navigator>
  );
};

export default TenantTabs;
