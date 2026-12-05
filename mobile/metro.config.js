module.exports = {
  resetCache: true,
  resolver: {
    sourceExts: ['js', 'jsx', 'ts', 'tsx', 'cjs', 'json', 'txt'],
  },
  transformer: {
    getTransformOptions: async () => ({
      transform: {
        experimentalImportSupport: false,
        inlineRequires: true,
      },
    }),
  },
};
