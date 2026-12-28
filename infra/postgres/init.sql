-- One database and login per service. These passwords are for local use only.
create user catalog with password 'catalog-local-only';
create database catalog owner catalog;
