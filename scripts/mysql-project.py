"""Manage only the user-authorized agri_help schema. Never prints credentials."""
import subprocess, pathlib, tempfile, sys, os
root=pathlib.Path(__file__).resolve().parent.parent
config=root/'config/application-local.properties'
properties={}
for line in config.read_text(encoding='utf-8-sig').splitlines():
 if line.strip() and not line.lstrip().startswith('#') and '=' in line:
  key,value=line.split('=',1);properties[key.strip()]=value.strip()
password=properties.get('spring.datasource.password','')
if '\n' in password or '\r' in password:raise SystemExit('Password must be a single line in local config.')
client=pathlib.Path('D:/mysql-5.7.44-winx64/bin/mysql.exe')
with tempfile.NamedTemporaryFile(mode='w',encoding='utf-8',suffix='.cnf',delete=False) as f:
 temp=pathlib.Path(f.name)
 escaped=password.replace('\\','\\\\').replace('"','\\"')
 f.write('[client]\nhost=localhost\nport=3306\nuser=root\npassword="'+escaped+'"\ndefault-character-set=utf8mb4\n')
def run(sql):
 result=subprocess.run([str(client),'--defaults-extra-file='+str(temp),'--batch','--skip-column-names'],input=sql,encoding='utf-8',stdout=subprocess.PIPE,stderr=subprocess.PIPE)
 if result.returncode:
  # MySQL client error messages do not contain the configured password.
  raise SystemExit(result.stderr)
 return result.stdout.strip()
try:
 print('MySQL version: '+run('SELECT VERSION();'))
 if '--initialize' in sys.argv:
  tables=int(run("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='agri_help';"))
  if tables:raise SystemExit('agri_help already contains tables; initialization stopped to preserve data.')
  for name in ['00-database.sql','01-schema.sql','02-seed.sql']:
   run((root/'sql'/name).read_text(encoding='utf-8'))
   print('Applied '+name)
 if '--script' in sys.argv:
  name=sys.argv[sys.argv.index('--script')+1]
  if name not in ['03-supply-period.sql']:raise SystemExit('Script not in the project migration allowlist.')
  run((root/'sql'/name).read_text(encoding='utf-8'));print('Applied '+name)
 if '--query' in sys.argv:
  print(run(sys.argv[sys.argv.index('--query')+1]))
 else:
  print(run("SELECT table_name FROM information_schema.tables WHERE table_schema='agri_help' ORDER BY table_name;"))
finally:
 temp.unlink(missing_ok=True)
