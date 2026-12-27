import React, { useEffect } from 'react'

// Topic 15: Higher Order Component - withLogger
export function withLogger(WrappedComponent, componentName) {
  return function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[withLogger HOC] Mounted: ${componentName}`, props)
      return () => console.log(`[withLogger HOC] Unmounted: ${componentName}`)
    }, [])

    return (
      <div style={{ border: '1px dashed #3b82f6', borderRadius: 8, padding: 12, marginTop: 8 }}>
        <small style={{ color: '#1e40af', fontWeight: 700 }}>HOC: withLogger({componentName})</small>
        <WrappedComponent {...props} />
      </div>
    )
  }
}

// Topic 16: Render Props pattern
export function DataTracker({ render }) {
  const [count, setCount] = React.useState(0)
  return render({
    count,
    increment: () => setCount((c) => c + 1),
    reset: () => setCount(0)
  })
}
