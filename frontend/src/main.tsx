import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import CarryoverAlertsReport from './CarryoverAlertsReport';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <CarryoverAlertsReport />
  </StrictMode>,
);
