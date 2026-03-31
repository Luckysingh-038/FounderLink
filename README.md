# 🚀 FounderLink - Startup & Investor Collaboration Platform

FounderLink is a microservices-based backend platform that connects **startup founders, investors, and co-founders** to collaborate, invest, and build successful startups.

---

## 📌 Overview

FounderLink enables:
- Founders to showcase startup ideas
- Investors to discover and invest in startups
- Team building through co-founder collaboration
- Secure communication between users
- Investment tracking and notifications

This system is built using **Spring Boot Microservices Architecture** for scalability and maintainability. :contentReference[oaicite:0]{index=0}

---

## 🎯 Business Goals

- Connect founders with potential investors
- Help investors discover high-potential startups
- Enable startup team building
- Ensure secure communication
- Provide transparent investment tracking

---

## 👥 User Roles

### 👨‍💼 Founder
- Create and manage startup ideas
- Raise funding
- Invite co-founders
- Communicate with investors

### 💰 Investor
- Discover startups
- Invest and track investments

### 🤝 Co-Founder
- Join startup teams
- Collaborate with founders

### 🛠 Admin
- Manage users
- Approve startups
- Monitor platform

---

## ⚙️ Tech Stack

- **Backend:** Spring Boot, Spring Cloud
- **Security:** Spring Security, JWT
- **Service Discovery:** Eureka Server
- **API Gateway:** Spring Cloud Gateway
- **Messaging:** RabbitMQ
- **Database:** MySQL / PostgreSQL
- **Build Tool:** Maven
- **Containerization:** Docker (via docker-compose)

---

## 🏗️ Microservices Architecture

- Auth Service
- User Service
- Startup Service
- Investment Service
- Team Service
- Messaging Service
- Notification Service
- API Gateway
- Eureka Discovery Server
- Config Server

---

## 🔑 Core Features

### 🔐 Authentication & Authorization
- JWT-based authentication
- Role-based access control

### 👤 User Profile Management
- Create and update profiles
- Manage skills and experience

### 🚀 Startup Management
- Create, update, delete startup ideas
- Track startup stages

### 🔍 Investor Discovery
- Search startups using filters
- View startup details

### 💵 Investment Management
- Invest in startups
- Track investment status

### 👥 Team Building
- Invite co-founders
- Manage team roles

### 💬 Messaging System
- Real-time communication
- Conversation history

### 🔔 Notifications
- Event-driven notifications using RabbitMQ

---

## 📡 Event-Driven Architecture

Uses RabbitMQ for asynchronous communication:

- Startup Created → Notify investors
- Investment Created → Notify founders
- Team Invitation → Notify users

---

## 🗄️ Database Design

Each microservice has its own database:
- User Table
- Startup Table
- Investment Table
- Team Table
- Message Table

---

## 🔐 Security

- JWT Authentication
- API Gateway validation
- Role-based access
