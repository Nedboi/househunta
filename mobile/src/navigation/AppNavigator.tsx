import React from 'react';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { useAuth } from '../contexts/AuthContext';
import { RootStackParamList } from '../types';
import AuthScreen from '../screens/AuthScreen';
import SelectRoleScreen from '../screens/auth/SelectRoleScreen';
import TenantTabs from '../navigation/TenantTabs';
import LandlordTabs from '../navigation/LandlordTabs';

const Stack = createNativeStackNavigator<RootStackParamList>();

const AppNavigator = () => {
  const { user, loading } = useAuth();

  if (loading) {
    return null;
  }

  return (
    <NavigationContainer>
      <Stack.Navigator screenOptions={{ headerShown: false }}>
        {!user ? (
          <>
            <Stack.Screen name="Auth" component={AuthScreen} />
            <Stack.Screen name="SelectRole" component={SelectRoleScreen} />
          </>
        ) : user.role === 'LANDLORD' ? (
          <Stack.Screen name="Main" component={LandlordTabs} />
        ) : (
          <Stack.Screen name="Main" component={TenantTabs} />
        )}
      </Stack.Navigator>
    </NavigationContainer>
  );
};

export default AppNavigator;
