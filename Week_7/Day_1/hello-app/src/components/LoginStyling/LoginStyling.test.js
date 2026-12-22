import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import LoginStyling from './LoginStyling';

describe('<LoginStyling />', () => {
  test('should mount', () => {
    render(<LoginStyling />);

    const loginStyling = screen.getByTestId('LoginStyling');

    expect(loginStyling).toBeInTheDocument();
  });
});