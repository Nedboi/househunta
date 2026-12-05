module.exports = {
  presets: ['module:metro-react-native-babel-config'],
  plugins: [
    ['@babel/plugin-transform-typescript', { allowDeclare: true }],
    ['react-native-reanimated/plugin'],
  ],
};
