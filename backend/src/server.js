require('dotenv').config({ quiet: true });
const os = require('os');
const app = require('./app');
const prisma = require('./prisma');

const PORT = Number(process.env.PORT) || 3000;
const HOST = process.env.HOST || '0.0.0.0'; // listen on all interfaces so emulator / real phone can connect

const server = app.listen(PORT, HOST, () => {
  const lanIps = Object.values(os.networkInterfaces()).flat()
    .filter((i) => i && i.family === 'IPv4' && !i.internal).map((i) => i.address);
  console.log(`🏸 BadmintonShop API running on port ${PORT}`);
  console.log(`   Web Admin Portal: http://localhost:${PORT}/admin`);
  console.log(`   API Health:       http://localhost:${PORT}/api/v1/health`);
  console.log(`   Android emulator: http://10.0.2.2:${PORT}/`);
  lanIps.forEach((ip) => console.log(`   Real device (LAN): http://${ip}:${PORT}/`));
});

async function shutdown() {
  server.close();
  await prisma.$disconnect();
  process.exit(0);
}
process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
