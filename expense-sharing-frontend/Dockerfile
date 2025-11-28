# ---------- build stage ----------
FROM node:20-alpine AS build
WORKDIR /app

# copy package files and install only dependencies first (cache friendly)
COPY package*.json ./
# If you use yarn: COPY yarn.lock ./
RUN npm ci --silent

# copy rest of source
COPY . .

# build (change to your build command if different)
ARG NODE_ENV=production
ENV NODE_ENV=${NODE_ENV}
RUN npm run build

# ---------- runtime stage ----------
FROM nginx:stable-alpine AS runtime
# remove default website
RUN rm -rf /usr/share/nginx/html/*

# copy compiled build from previous stage
# adjust 'dist' -> 'build' if your build output is build/
COPY --from=build /app/dist /usr/share/nginx/html

# optional: copy custom nginx config
# COPY nginx.conf /etc/nginx/conf.d/default.conf

# expose port (container)
EXPOSE 80

# healthcheck (optional)
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s \
  CMD wget --quiet --tries=1 --spider http://localhost/ || exit 1

CMD ["nginx", "-g", "daemon off;"]
