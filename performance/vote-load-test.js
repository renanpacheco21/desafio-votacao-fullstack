import http from 'k6/http';
import { check } from 'k6';
import { generateCpf } from './helpers/cpf.js';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
    stages: [
        { duration: '30s', target: 100 },
        { duration: '2m', target: 100 },

        { duration: '30s', target: 150 },
        { duration: '2m', target: 150 },

        { duration: '30s', target: 200 },
        { duration: '2m', target: 200 },

        { duration: '30s', target: 300 },
        { duration: '2m', target: 300 },

        { duration: '1m', target: 0 },
    ],

    thresholds: {
        http_req_failed: ['rate<0.01'],
        http_req_duration: ['p(95)<500'],
        checks: ['rate>0.99'],
    },
};

export function setup() {
    const headers = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const agendaResponse = http.post(
        `${BASE_URL}/api/v1/agendas`,
        JSON.stringify({
            title: `Performance Test - ${Date.now()}`,
            description: 'Agenda created automatically by k6.',
        }),
        headers
    );

    if (agendaResponse.status !== 201) {
        throw new Error(
            `Failed to create agenda: ${agendaResponse.status} - ${agendaResponse.body}`
        );
    }

    const agenda = agendaResponse.json();

    const sessionResponse = http.post(
        `${BASE_URL}/api/v1/agendas/${agenda.id}/sessions`,
        JSON.stringify({
            durationInMinutes: 30,
        }),
        headers
    );

    if (sessionResponse.status !== 201) {
        throw new Error(
            `Failed to open voting session: ${sessionResponse.status} - ${sessionResponse.body}`
        );
    }

    const session = sessionResponse.json();

    if (session.status !== 'OPEN') {
        throw new Error(
            `Voting session was created with unexpected status: ${session.status}`
        );
    }

    console.log(`Agenda created: ${agenda.id}`);
    console.log(`Voting session opened: ${session.id}`);

    return {
        agendaId: agenda.id,
        sessionId: session.id,
        cpfSeed: Date.now(),
    };
}

export default function (data) {
    const cpfSequence =
        (data.cpfSeed % 500000000) +
        ((__VU - 1) * 1000000) +
        __ITER + 1;

    const cpf = generateCpf(cpfSequence);

    const choice = __ITER % 2 === 0 ? 'YES' : 'NO';

    const response = http.post(
        `${BASE_URL}/api/v1/agendas/${data.agendaId}/sessions/${data.sessionId}/votes`,
        JSON.stringify({
            cpf,
            choice,
        }),
        {
            headers: {
                'Content-Type': 'application/json',
            },
        }
    );

    check(response, {
        'vote registered successfully': (r) => r.status === 201,
    });
}

export function teardown(data) {
    const response = http.get(
        `${BASE_URL}/api/v1/agendas/${data.agendaId}/result`
    );

    const success = check(response, {
        'voting result retrieved successfully': (r) => r.status === 200,
    });

    if (success) {
        console.log(`Final voting result: ${response.body}`);
    } else {
        console.error(
            `Failed to retrieve voting result: ${response.status} - ${response.body}`
        );
    }
}