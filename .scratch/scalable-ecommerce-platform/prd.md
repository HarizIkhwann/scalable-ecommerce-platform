# PRD: Scalable E-Commerce Platform

Source brief: https://roadmap.sh/projects/scalable-ecommerce-platform

## Problem

A person reviewing this portfolio cannot judge microservice skills from a repository that only describes them. They need to start the system on a laptop in minutes, buy something, and see how the services cooperate, including when things go wrong.

## Who it is for

- **The reviewer** (a recruiter or engineer) who clones the repository and runs it.
- **Its author**, who uses it to show and explain the design.
- Inside the shop: **Visitors**, **Customers** and one **Admin**.

## Success

A fresh clone reaches a paid Order within 5 minutes of `docker compose up`, not counting the first image download and build, with no accounts or keys needed.

## Stories

1. As a reviewer, I want one command to start a seeded shop, so that I can try it at once.
2. As a Visitor, I want to browse, filter and search Products, so that I can find something.
3. As a Visitor, I want to register and sign in, so that I can buy.
4. As a Customer, I want to keep a profile with my address and phone, so that my Order reaches me.
5. As a Customer, I want to add, change and remove Products in my Cart, so that I buy what I mean to.
6. As a Customer, I want stock reserved while I pay, so that I never pay for something sold out.
7. As a Customer, I want to pay safely, so that my card details never touch the shop.
8. As a Customer, I want to see my Orders and their status, so that I know what is happening.
9. As a Customer, I want Notifications about my Order, so that I need not keep checking.
10. As a Customer, I want to cancel before shipping and be refunded, so that a mistake costs nothing.
11. As an Admin, I want to manage Products and stock and move Orders to Shipped and Delivered, so that the shop runs.
12. As a reviewer, I want to see logs and metrics across services, so that I can follow one Order through the system.
13. As a reviewer, I want to run it on Kubernetes and see a service scale, so that I can judge the deployment work.
14. As the author, I want every change linted, type checked, tested and built automatically, so that the repository stays sound.

## Out of scope

Live demo hosting, real money, multiple sellers, reviews, wishlists, mobile apps, tax, discount codes, currencies other than MYR, languages other than English, partial refunds, returns after shipping, image upload, category management, addresses outside Malaysia, guest carts, password reset, email verification, gRPC, Docker Swarm, automated deployment.
