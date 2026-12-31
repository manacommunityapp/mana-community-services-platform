function fn() {
  return {
    baseUrl: karate.properties['karate.baseUrl'] || 'http://localhost:8080',
    residentToken: karate.properties['karate.residentToken'] || '',
    adminToken: karate.properties['karate.adminToken'] || '',
    communityId: karate.properties['karate.communityId'] || '1'
  };
}
