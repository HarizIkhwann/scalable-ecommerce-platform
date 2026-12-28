-- One database and login per service; safe to run on every start.
-- These passwords are for local use only.
select 'create user catalog password ''catalog-local-only'''
  where not exists (select from pg_roles where rolname = 'catalog') \gexec
select 'create database catalog owner catalog'
  where not exists (select from pg_database where datname = 'catalog') \gexec
revoke connect on database catalog from public;

select 'create user users password ''users-local-only'''
  where not exists (select from pg_roles where rolname = 'users') \gexec
select 'create database users owner users'
  where not exists (select from pg_database where datname = 'users') \gexec
revoke connect on database users from public;
