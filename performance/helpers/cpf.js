export function generateCpf(sequence) {
    const base = String(sequence).padStart(9, '0').split('').map(Number);

    if (base.length !== 9 || sequence < 1 || sequence > 999999999) {
        throw new Error('Invalid CPF sequence');
    }

    const calculateDigit = (digits, initialWeight) => {
        const sum = digits.reduce(
            (total, digit, index) => total + digit * (initialWeight - index),
            0
        );

        const remainder = (sum * 10) % 11;

        return remainder === 10 ? 0 : remainder;
    };

    const firstDigit = calculateDigit(base, 10);
    const secondDigit = calculateDigit([...base, firstDigit], 11);

    return [...base, firstDigit, secondDigit].join('');
}