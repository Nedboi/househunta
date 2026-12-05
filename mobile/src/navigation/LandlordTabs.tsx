import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { LandlordTabParamList } from '../types';
import DashboardScreen from '../screens/landlord/DashboardScreen';
import PropertiesScreen from '../screens/landlord/PropertiesScreen';
import MatchesScreen from '../screens/landlord/MatchesScreen';
import ProfileScreen from '../screens/landlord/ProfileScreen';
import { TabBarIcon } from '../components/TabBarIcon';

const Tab = createBottomTabNavigator<LandlordTabParamList>();

const LandlordTabs = () => {
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        tabBarIcon: ({ focused, color, size }) => (
          <TabBarIcon route={route.name} focused={focused} color={color} size={size} isLandlord={true} />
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
      <Tab.Screen name="Dashboard" component={DashboardScreen} />
      <Tab.Screen name="Properties" component={PropertiesScreen} />
      <Tab.Screen name="Matches" component={MatchesScreen} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
    </Tab.Navigator>
  );
};

export default LandlordTabs;
