FROM node:20-alpine

WORKDIR /app

COPY package*.json ./

RUN npm install

RUN npm install -g @angular/cli@18.2.19

COPY . .

EXPOSE 4200

CMD ["npm", "run", "start"]
