import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: 10,
    duration: '30s',
};

const CITIES = ['Istanbul, Turkey', 'Ankara, Turkey', 'Izmir, Turkey'];
const NAMES = ['Ahmet', 'Ayse', 'Mehmet', 'Elif'];

export default function () {
    const city = CITIES[Math.floor(Math.random() * CITIES.length)];
    const name = NAMES[Math.floor(Math.random() * NAMES.length)];
    const email = `loadtest_${__VU}_${__ITER}_${Date.now()}@example.com`;

    const payload = JSON.stringify({
        name: name,
        email: email,
        address: city,
        dateOfBirth: '1995-05-10',
    });

    const params = {
        headers: { 'Content-Type': 'application/json' },
    };

    const res = http.post('http://localhost:4000/patients', payload, params);

    const success = check(res, {
        'status is 201': (r) => r.status === 201,
    });

    if (!success) {
        console.log(`FAIL: status=${res.status} body=${res.body}`);
    }
}