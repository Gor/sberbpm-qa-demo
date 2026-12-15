import { defineConfig } from '@rsbuild/core';
import { pluginReact } from '@rsbuild/plugin-react';

export default defineConfig({
  plugins: [pluginReact()],
  source: {
    entry: { index: './src/main.tsx' },
  },
  html: {
    template: './src/index.html',
  },
  output: {
    // Абсолютные пути: страница /objects/42 должна находить ассеты в корне.
    assetPrefix: '/',
    distPath: { root: 'dist' },
  },
  server: {
    port: 3000,
    historyApiFallback: true,
    // В разработке запросы к API идут на сервер.
    proxy: { '/v1': 'http://localhost:8090' },
  },
});
