import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import Welcome from './Welcome';

describe('<Welcome />', () => {
  test('should mount', () => {
    render(<Welcome />);

    const welcome = screen.getByTestId('Welcome');

    expect(welcome).toBeInTheDocument();
  });
});