import { Route, Routes } from 'react-router';
import { AppHeader } from './components/AppHeader';
import { ObjectPage } from './pages/ObjectPage';
import { RegistryPage } from './pages/RegistryPage';
import styles from './App.module.css';

export function App() {
  return (
    <>
      <AppHeader />
      <main className={styles.content}>
        <Routes>
          <Route path="/" element={<RegistryPage />} />
          <Route path="/objects/:id" element={<ObjectPage />} />
          <Route path="*" element={<RegistryPage />} />
        </Routes>
      </main>
    </>
  );
}
