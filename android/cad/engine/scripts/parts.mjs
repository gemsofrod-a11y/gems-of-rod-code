// Un contrôle réparti sur les cœurs de la machine (mêmes cas, plus vite) : node scripts/parts.mjs [test-motion.mjs]
import { spawn } from 'node:child_process';
import os from 'node:os';
const n = Math.max(1, os.cpus().length), here = new URL('./' + (process.argv[2] || 'test-ear.mjs'), import.meta.url).pathname;
const codes = await Promise.all([...Array(n)].map((_, i) => new Promise(ok => spawn(process.execPath, [here], { stdio: 'inherit', env: { ...process.env, PART: `${i}/${n}` } }).on('exit', ok))));
process.exit(codes.some(Boolean) ? 1 : 0);
