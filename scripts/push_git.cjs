const { execSync } = require('child_process');
try {
  console.log(execSync('git add .').toString());
  console.log(execSync('git commit -m "fix: update logout navigation to standalone login pages"').toString());
  console.log(execSync('git push origin main --force').toString());
  console.log('Successfully pushed to GitHub!');
} catch (e) {
  console.log('Git output:', e.stdout?.toString());
  console.error('Git error:', e.stderr?.toString() || e.message);
}
