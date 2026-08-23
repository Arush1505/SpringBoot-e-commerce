# SpringBoot-e-commerce
This is Spring Boot - E commerece app

# E-Commerce Application

A full-stack e-commerce application built with React and Spring Boot, featuring product management, product search, cart and order management, and an AI-powered chatbot using RAG.

## Features

- Product listing, viewing, adding, updating, and deleting
- Product search by name, description, brand, and category
- Add products to cart and place orders
- View order history
- AI-powered product and order assistant
- RAG-based semantic search using PostgreSQL + pgvector
- Ollama LLM integration through Spring AI
- Dockerized PostgreSQL with pgvector

## Tech Stack

**Frontend**
- React

**Backend**
- Spring Boot
- Spring Data JPA
- Spring AI

**Database**
- PostgreSQL 16
- pgvector

**AI**
- Ollama
- RAG (Retrieval-Augmented Generation)
- PgVectorStore

**Deployment**
- Docker

## Architecture

```text
React Frontend
      ↓
Spring Boot REST APIs
      ↓
Controllers
      ↓
Services
      ↓
Repositories
      ↓
PostgreSQL

AI Flow:
User Query
     ↓
ChatBotService
     ↓
PgVectorStore
     ↓
PostgreSQL + pgvector
     ↓
Relevant Documents
     ↓
ChatClient
     ↓
Ollama
     ↓
AI Response

Demo Video : https://drive.google.com/file/d/12MK_HWYdB43kKZCFIjwO_TQ__hsq_sEr/view?usp=sharing
